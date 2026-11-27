package egovframework.com.filter;

import egovframework.com.security.GatewayInternalAuthVerifier;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Gateway 서명 검증 필터 (서명 없는 직접 호출 차단)
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AuthorizeFilter extends OncePerRequestFilter {

    // 정적 리소스 디렉터리 하위 파일만 검증 제외
    private static final Pattern STATIC_RESOURCE = Pattern.compile(
            "^/(?:[\\w-]+/)*(?:css|js|img|images|fonts|error|ckeditor5_simple)/[\\w./-]+"
                    + "\\.(?:css|js|map|json|png|jpe?g|gif|svg|webp|woff2?|ttf|otf|eot|ico|html)$");

    private final GatewayInternalAuthVerifier gatewayInternalAuthVerifier;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (!gatewayInternalAuthVerifier.verify(request)) {
            log.warn("Access denied: invalid or missing gateway signature");
            response.sendRedirect(request.getContextPath() + "/error/403.html");
            return;
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // servletPath: 경로 파라미터(;) 제거·디코딩·정규화된 경로 (getRequestURI 기반 우회 방지)
        String path = request.getServletPath();
        return !path.contains("..") && (STATIC_RESOURCE.matcher(path).matches() || isApiDocs(path));
    }

    // springdoc 경로 (springdoc.*.enabled=true 일 때만 노출)
    private boolean isApiDocs(String path) {
        return path.startsWith("/swagger-ui/") || path.equals("/swagger-ui.html")
                || path.startsWith("/v3/api-docs") || path.startsWith("/webjars/");
    }

}
