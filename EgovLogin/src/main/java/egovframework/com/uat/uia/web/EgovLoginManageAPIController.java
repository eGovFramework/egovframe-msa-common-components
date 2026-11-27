package egovframework.com.uat.uia.web;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.ExceptionHandler;

import egovframework.com.uat.uia.service.impl.EgovSecurityMetadataRefresher;

import egovframework.com.uat.uia.service.*;
import egovframework.com.uat.uia.token.AuthorizeToken;
import egovframework.com.uat.uia.token.AuthorizeTokenService;
import egovframework.com.uat.uia.util.EgovJwtProvider;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.boot.security.userdetails.util.EgovUserDetailsHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller("uiaEgovLoginManageAPIController")
@RequestMapping("/uat/uia")
@RequiredArgsConstructor
@Slf4j
public class EgovLoginManageAPIController {

    @Value("${egov.login.lock}")
    private String lock;

    @Value("${egov.login.lockCount}")
    private String lockCount;

    private final EgovLoginManageService service;
    private final EgovJwtProvider jwtProvider;
    private final ReloadableResourceBundleMessageSource messageSource;
    private final AuthenticationManager authenticationManager;
    private final AuthorizeTokenService authorizeTokenService;
    private final EgovSecurityMetadataRefresher securityMetadataRefresher;

    // 로그인 실패 응답 (내부 예외 메시지는 클라이언트에 노출하지 않음)
    private ResponseEntity<Map<String, Object>> loginFailure(HttpServletRequest request) {
        Map<String, Object> message = new HashMap<>();
        message.put("status", "loginFailure");
        message.put("errors", messageSource.getMessage("fail.common.login", null, request.getLocale()));
        return ResponseEntity.ok(message);
    }

    /**
     * 로그인 처리 중 저장소(Redis: 로그인 실패 횟수·토큰, DB) 오류는 아이디·비밀번호 오류와 구분해 안내하고 원인을 로그로 남긴다.
     * (예: REDIS_HOST·REDIS_PORT·REDIS_PASSWORD 가 실행 중인 Redis 와 맞지 않는 경우)
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> storageFailure(DataAccessException e, HttpServletRequest request) {
        log.error("Login storage error (check Redis/DB connection settings): {}", e.getMostSpecificCause().getMessage());
        Map<String, Object> message = new HashMap<>();
        message.put("status", "loginFailure");
        message.put("errors", messageSource.getMessage("fail.request.msg", null, request.getLocale()));
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(message);
    }

    @PostMapping("/actionLogin")
    public ResponseEntity<?> actionLogin(@RequestBody LoginVO loginVO, HttpServletRequest request, HttpServletResponse response) {
        if (ObjectUtils.isEmpty(loginVO) || ObjectUtils.isEmpty(loginVO.getUserId())
                || ObjectUtils.isEmpty(loginVO.getUserPw()) || ObjectUtils.isEmpty(loginVO.getUserSe())) {
            return loginFailure(request);
        }

        Map<String, Object> incorrect = loginIncorrect(loginVO, request);
        if (!incorrect.isEmpty()) {
            return ResponseEntity.ok(incorrect);
        }

        LoginDTO loginDTO = service.actionLogin(loginVO);
        boolean lockEnabled = Boolean.parseBoolean(this.lock);
        if (ObjectUtils.isEmpty(loginDTO)) {
            if (lockEnabled && service.recordLoginFailure(loginVO, Integer.parseInt(lockCount))) {
                return ResponseEntity.ok(lockedMessage(request));
            }
            return loginFailure(request);
        }
        if (lockEnabled) {
            service.clearLoginFailure(loginVO);
        }

        try {
            // 1. Spring Security 권한 조회 후 컨텍스트 즉시 해제 (롤-권한 매핑은 DB 에서 다시 읽어 최신 상태로 반영)
            securityMetadataRefresher.refresh();
            Authentication authentication = new UsernamePasswordAuthenticationToken(loginDTO.getId(), loginDTO.getPassword());
            SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(authentication));
            List<Map.Entry<String, String>> rolePatternList = EgovUserDetailsHelper.getRoleAndPatternList();
            List<String> authorList = EgovUserDetailsHelper.getAuthorities();
            String accessiblePatterns = EgovUserDetailsHelper.getAccessiblePatterns(rolePatternList, authorList);
            new SecurityContextLogoutHandler().logout(request, response, authentication);

            LoginVO tokenVO = new LoginVO();
            tokenVO.setUserId(loginDTO.getId());
            tokenVO.setName(loginDTO.getName());
            tokenVO.setUniqId(loginDTO.getUniqId());
            tokenVO.setAuthorList(accessiblePatterns);

            // 2. 토큰 발급 및 Redis 저장 (기존 토큰 폐기)
            String accessToken = jwtProvider.createAccessToken(tokenVO);
            String refreshToken = jwtProvider.createRefreshToken(tokenVO);
            String refreshExpiration = jwtProvider.getRefreshExpiration();

            AuthorizeToken oldAuthToken = authorizeTokenService.findToken(tokenVO.getUserId());
            if (!ObjectUtils.isEmpty(oldAuthToken)) {
                authorizeTokenService.deleteTokenById(oldAuthToken.getTokenKey());
                authorizeTokenService.deleteToken(tokenVO.getUserId());
            }
            String tokenKey = jwtProvider.generateHash(accessToken);
            authorizeTokenService.saveTokenById(tokenKey, tokenVO.getUserId(), refreshExpiration);
            authorizeTokenService.saveToken(tokenVO.getUserId(), tokenKey, refreshToken, refreshExpiration);

            // 3. 토큰은 HttpOnly 쿠키로만 전달 (응답 본문 미포함)
            long accessMaxAge = Long.parseLong(jwtProvider.getAccessExpiration()) / 1000 + 60;
            long refreshMaxAge = Long.parseLong(refreshExpiration) / 1000;
            response.addHeader(HttpHeaders.SET_COOKIE, jwtProvider.createCookie("accessToken", accessToken, accessMaxAge).toString());
            response.addHeader(HttpHeaders.SET_COOKIE, jwtProvider.createCookie("refreshToken", refreshToken, refreshMaxAge).toString());

            Map<String, Object> message = new HashMap<>();
            message.put("status", "loginSuccess");
            message.put("userInfo", loginDTO.getName() + "(" + loginDTO.getId() + ")");
            message.put("userId", loginDTO.getId());
            message.put("errors", "");
            return ResponseEntity.ok(message);
        } catch (AuthenticationException | JwtException | DataAccessException | IllegalArgumentException e) {
            log.error("Login process error: {}", e.getMessage(), e);
            return loginFailure(request);
        }
    }

    public Map<String, Object> loginIncorrect(LoginVO loginVO, HttpServletRequest request) {
        Map<String, Object> message = new HashMap<>();

        // 로그인 제한 기능(egov.login.lock)을 쓰지 않으면 접속 IP 제한·계정 잠금 모두 적용하지 않는다.
        if (!Boolean.parseBoolean(this.lock)) {
            return message;
        }

        // 접속 IP 제한: 정책(LMTT_AT=Y)에 등록된 IP 에서의 접근 차단
        LoginPolicyVO loginPolicyVO = new LoginPolicyVO();
        loginPolicyVO.setEmployerId(loginVO.getUserId());
        loginPolicyVO = service.loginPolicy(loginPolicyVO);
        if (!ObjectUtils.isEmpty(loginPolicyVO) && "Y".equals(loginPolicyVO.getLmttAt())
                && request.getRemoteAddr().equals(loginPolicyVO.getIpInfo())) {
            message.put("status", "loginFailure");
            message.put("errors", messageSource.getMessage("fail.common.login.ip", null, request.getLocale()));
            return message;
        }

        // 잠긴 계정은 비밀번호 일치 여부와 무관하게 차단 (잠금 우회 방지)
        if (service.isLocked(loginVO, Integer.parseInt(lockCount))) {
            return lockedMessage(request);
        }
        return message;
    }

    private Map<String, Object> lockedMessage(HttpServletRequest request) {
        Map<String, Object> message = new HashMap<>();
        message.put("status", "loginFailure");
        message.put("errors", messageSource.getMessage("fail.common.loginIncorrect",
                new Object[]{lockCount, request.getLocale()}, request.getLocale()));
        return message;
    }

    // Gateway 전용: refreshToken 이 Redis 에 저장된 최신 토큰인지 확인
    @GetMapping("/validateRefreshToken")
    @ResponseBody
    public Mono<Boolean> validateRefreshToken(@RequestHeader String refreshToken, HttpServletRequest request, HttpServletResponse response) {
        try {
            String username = jwtProvider.decrypt(jwtProvider.extractUserId(refreshToken));
            AuthorizeToken authToken = ObjectUtils.isEmpty(username) ? null : authorizeTokenService.findToken(username);
            if (!ObjectUtils.isEmpty(authToken) && authToken.getRefreshToken().equals(refreshToken)) {
                return Mono.just(true);
            }
            if (!ObjectUtils.isEmpty(authToken)) {
                authorizeTokenService.deleteTokenById(authToken.getTokenKey());
                authorizeTokenService.deleteToken(username);
            }
        } catch (JwtException | IllegalArgumentException | DataAccessException e) {
            log.warn("validateRefreshToken failed: {}", e.getMessage());
        }
        jwtProvider.deleteCookie(request, response, "accessToken");
        jwtProvider.deleteCookie(request, response, "refreshToken");
        return Mono.just(false);
    }

    // Gateway 전용: refreshToken 으로 accessToken 재발급
    @GetMapping("/recreateAccessToken")
    @ResponseBody
    public ResponseEntity<?> recreateAccessToken(@RequestHeader String refreshToken) {
        try {
            String username = jwtProvider.decrypt(jwtProvider.extractUserId(refreshToken));
            AuthorizeToken authToken = ObjectUtils.isEmpty(username) ? null : authorizeTokenService.findToken(username);
            if (ObjectUtils.isEmpty(authToken) || !authToken.getRefreshToken().equals(refreshToken)) {
                return ResponseEntity.badRequest().body("Invalid refresh token");
            }

            String newAccessToken = jwtProvider.recreateAccessToken(refreshToken);
            String newTokenKey = jwtProvider.generateHash(newAccessToken);
            String refreshExpiration = jwtProvider.getRefreshExpiration();
            authorizeTokenService.deleteTokenById(authToken.getTokenKey());
            authorizeTokenService.saveTokenById(newTokenKey, username, refreshExpiration);
            authorizeTokenService.saveToken(username, newTokenKey, refreshToken, refreshExpiration);

            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", newAccessToken);
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (JwtException | IllegalArgumentException | DataAccessException e) {
            log.warn("recreateAccessToken failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Invalid refresh token");
        }
    }

    @PostMapping("/actionLogout")
    public ResponseEntity<?> actionLogout(@RequestHeader(value = "refreshToken", required = false) String refreshToken,
                                          HttpServletRequest request, HttpServletResponse response) {
        Map<String, Object> message = new HashMap<>();
        // 헤더 미전달 시 쿠키의 refreshToken 으로 Redis 토큰 폐기
        String token = ObjectUtils.isEmpty(refreshToken) ? jwtProvider.getCookie(request, "refreshToken") : refreshToken;
        try {
            if (!ObjectUtils.isEmpty(token)) {
                String username = jwtProvider.decrypt(jwtProvider.extractUserId(token));
                AuthorizeToken authToken = ObjectUtils.isEmpty(username) ? null : authorizeTokenService.findToken(username);
                if (!ObjectUtils.isEmpty(authToken)) {
                    authorizeTokenService.deleteTokenById(authToken.getTokenKey());
                    authorizeTokenService.deleteToken(username);
                }
            }
            message.put("status", "success");
            message.put("error", "");
        } catch (JwtException | IllegalArgumentException | DataAccessException e) {
            log.warn("actionLogout failed: {}", e.getMessage());
            message.put("status", "error");
            message.put("error", "Logout failed");
        }
        jwtProvider.deleteCookie(request, response, "accessToken");
        jwtProvider.deleteCookie(request, response, "refreshToken");
        return ResponseEntity.ok(message);
    }

    @GetMapping("/loginFailure")
    public ResponseEntity<?> loginFailureView(HttpServletRequest request) {
        return loginFailure(request);
    }

    @PostMapping("/accessDenied")
    public ResponseEntity<?> accessDenied(HttpServletRequest request) {
        return loginFailure(request);
    }

    @PostMapping("/consurentExpired")
    public ResponseEntity<?> consurentExpired(HttpServletRequest request) {
        return loginFailure(request);
    }

    @GetMapping("/defaultTarget")
    public String defaultTarget() {
        return "redirect:/";
    }

    @PostMapping("/csrfAccessDenied")
    public ResponseEntity<?> csrfAccessDenied(HttpServletRequest request) {
        return loginFailure(request);
    }

}
