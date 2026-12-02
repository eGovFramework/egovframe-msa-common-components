package egovframework.com.filter;

import egovframework.com.config.GatewayJwtProvider;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.ObjectUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.regex.Pattern;

@Component
@Slf4j
public class AuthGatewayFilterFactory extends AbstractGatewayFilterFactory<AuthGatewayFilterFactory.Config> {

    // 정적 리소스 디렉터리 하위 파일만 인증 제외 (하위 서비스 AuthorizeFilter 와 동일 규칙)
    private static final Pattern STATIC_RESOURCE = Pattern.compile(
            "^/(?:[\\w-]+/)*(?:css|js|img|images|fonts|error|ckeditor5_simple)/[\\w./-]+"
                    + "\\.(?:css|js|map|json|png|jpe?g|gif|svg|webp|woff2?|ttf|otf|eot|ico|html)$");

    private final WebClient.Builder webClientBuilder;
    private final GatewayJwtProvider gatewayJwtProvider;

    public AuthGatewayFilterFactory(WebClient.Builder webClientBuilder, GatewayJwtProvider gatewayJwtProvider) {
        super(Config.class);
        this.webClientBuilder = webClientBuilder;
        this.gatewayJwtProvider = gatewayJwtProvider;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getURI().getPath();

            if (isStaticResource(path)) {
                return chain.filter(exchange);
            }

            String accessToken = gatewayJwtProvider.getCookie(exchange.getRequest(), "accessToken");
            String refreshCookie = gatewayJwtProvider.getCookie(exchange.getRequest(), "refreshToken");
            // accessToken 쿠키 만료(삭제) 후에도 refreshToken 이 있으면 재발급 시도
            int accessValidationStatus = ObjectUtils.isEmpty(accessToken) && !ObjectUtils.isEmpty(refreshCookie)
                    ? 401 : gatewayJwtProvider.accessValidateToken(accessToken);
            if (accessValidationStatus == 400) {
                log.debug("AuthGatewayFilterFactory accessToken invalid");
                return onError(exchange);
            }

            if (accessValidationStatus == 401) {
                log.debug("##### AuthGatewayFilterFactory accessToken expired (401), checking refreshToken...");

                String refreshToken = refreshCookie;
                if (ObjectUtils.isEmpty(refreshToken)) {
                    log.debug("##### AuthGatewayFilterFactory refreshToken is null.");
                    return onError(exchange);
                }

                int refreshValidationStatus = gatewayJwtProvider.refreshValidateToken(refreshToken);
                if (refreshValidationStatus == 400 || refreshValidationStatus == 401) {
                    log.debug("##### AuthGatewayFilterFactory refreshToken invalid.");
                    return onError(exchange);
                }

                log.debug("##### AuthGatewayFilterFactory validating refresh token...");
                return webClientBuilder.build().get()
                        .uri("http://EGOVLOGIN/uat/uia/validateRefreshToken")
                        .header("refreshToken", refreshToken)
                        .retrieve()
                        .bodyToMono(Boolean.class)
                        .flatMap(isValid -> {
                            if (Boolean.TRUE.equals(isValid)) {
                                log.debug("##### Refresh token is valid, generating new access token...");
                                return regenerateAccessToken(exchange, refreshToken, chain);
                            } else {
                                log.debug("##### AuthGatewayFilterFactory refreshToken invalid.");
                                return onError(exchange);
                            }
                        })
                        .onErrorResume(error -> {
                            log.error("##### Error during refresh token validation: ", error);
                            return onError(exchange);
                        });
            }

            // URL별로 접근 가능한 역할 확인
            String authList = gatewayJwtProvider.extractAuthLs(accessToken);
            String param = getParamFromPath(path);
            if (!isPathAuthorized(path, authList)) {
                return onForbidden(exchange, param);
            }

            ServerHttpRequest request = gatewayJwtProvider.headerSetting(exchange, accessToken);
            return chain.filter(exchange.mutate().request(request).build());
        };
    }

    private Mono<Void> regenerateAccessToken(ServerWebExchange exchange, String refreshToken, GatewayFilterChain chain) {
        return webClientBuilder.build().get()
                .uri("http://EGOVLOGIN/uat/uia/recreateAccessToken")
                .header("refreshToken", refreshToken)
                .retrieve()
                .bodyToMono(Map.class)
                .flatMap(response -> {
                    if (ObjectUtils.isEmpty(response) || !response.containsKey("accessToken")) {
                        log.debug("##### AuthGatewayFilterFactory recreateAccessToken response is invalid.");
                        return onError(exchange);
                    }
                    
                    String newAccessToken = (String) response.get("accessToken");
                    log.debug("##### New access token received, validating and setting headers...");
                    
                    // 새로운 accessToken 유효성 검증
                    int newAccessValidationStatus = gatewayJwtProvider.accessValidateToken(newAccessToken);
                    if (newAccessValidationStatus == 400 || newAccessValidationStatus == 401) {
                        log.debug("##### AuthGatewayFilterFactory new accessToken invalid.");
                        return onError(exchange);
                    }
                    
                    // 새로운 accessToken을 쿠키에 설정
                    long accessCookieMaxAge = Duration.ofMillis(Long.parseLong(gatewayJwtProvider.getAccessExpiration())).getSeconds();
                    ResponseCookie accessTokenCookie = ResponseCookie.from("accessToken", newAccessToken)
                            .httpOnly(true)
                            .secure(gatewayJwtProvider.isCookieSecure())
                            .path("/")
                            .maxAge(accessCookieMaxAge + 10)
                            .sameSite("Strict")
                            .build();
                    exchange.getResponse().addCookie(accessTokenCookie);
                    
                    // URL별로 접근 가능한 역할 확인 (새로운 accessToken으로)
                    String path = exchange.getRequest().getURI().getPath();
                    String authList = gatewayJwtProvider.extractAuthLs(newAccessToken);
                    String param = getParamFromPath(path);
                    if (!isPathAuthorized(path, authList)) {
                        return onForbidden(exchange, param);
                    }
                    
                    // 새로운 accessToken으로 헤더 설정
                    ServerHttpRequest request = gatewayJwtProvider.headerSetting(exchange, newAccessToken);
                    return chain.filter(exchange.mutate().request(request).build());
                })
                .onErrorResume(error -> {
                    log.error("##### Error while regenerating access token: ", error);
                    return onError(exchange);
                });
    }

    private Mono<Void> onError(ServerWebExchange exchange) {
        // Remove accessToken, refreshToken cookie
        deleteCookie(exchange, "accessToken");
        deleteCookie(exchange, "refreshToken");
        return redirectToErrorPage(exchange, "/uat/uia/loginView", "0");
    }

    private Mono<Void> onForbidden(ServerWebExchange exchange, String param) {
        return redirectToErrorPage(exchange, "/uat/uia/loginForbidden", param);
    }

    private Mono<Void> redirectToErrorPage(ServerWebExchange exchange, String errorPage, String param) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FOUND); // 302 Redirect
        String redirectUrl = "";
        if ("0".equals(param)) {
            redirectUrl = UriComponentsBuilder.fromUriString(errorPage)
                    .build()
                    .toUriString();
        } else {
            // 쿼리 파라미터 추가
            redirectUrl = UriComponentsBuilder.fromUriString(errorPage)
                    .queryParam("pathCode", param)
                    .build()
                    .toUriString();
        }

        response.getHeaders().set(HttpHeaders.LOCATION, redirectUrl);
        DataBuffer buffer = response.bufferFactory().wrap(("Redirecting to Page").getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private void deleteCookie(ServerWebExchange exchange, String cookieName) {
        ServerHttpResponse response = exchange.getResponse();
        ResponseCookie deletedRefreshToken = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(gatewayJwtProvider.isCookieSecure())
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();
        response.addCookie(deletedRefreshToken);
    }

    // 경로 파라미터(;)·상위 경로(..)가 포함된 요청은 정적 리소스로 보지 않음
    private boolean isStaticResource(String path) {
        return !path.contains(";") && !path.contains("..") && STATIC_RESOURCE.matcher(path).matches();
    }

    private String getParamFromPath(String path) {
        if (path.contains("/uat/uap")) {
            return "1";
        } else if (path.contains("/sec")) {
            return "2";
        } else if (path.contains("/cop")) {
            return "3";
        } else if (path.contains("/uss")) {
            return "4";
        } else if (path.contains("/sym")) {
            return "5";
        } else if (path.contains("/ext")) {
            return "6";
        }
        return "0";
    }

    // 권한 URL 패턴: 정규식(\A...\Z, MSATNROLEINFO.ROLE_PTTRN 기본 형식) 또는 Ant 패턴
    private boolean isPathAuthorized(String path, String authorizedPatternCsv) {
        AntPathMatcher matcher = new AntPathMatcher();
        String[] patterns = authorizedPatternCsv.split(",");
        for (String pattern : patterns) {
            String trimmed = pattern.trim();
            boolean matched = trimmed.startsWith("\\A")
                    ? Pattern.compile(trimmed).matcher(path).matches()
                    : matcher.match(trimmed, path);
            if (matched) {
                return true;
            }
        }
        return false;
    }

    @Setter
    @Getter
    public static class Config {
        private boolean preLogger;
        private boolean postLogger;
    }

}
