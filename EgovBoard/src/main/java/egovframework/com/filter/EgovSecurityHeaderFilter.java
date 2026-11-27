package egovframework.com.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 모든 응답에 보안 헤더를 추가하는 필터 (EgovBoardFilter 에서 /* 로 등록)
 */
public class EgovSecurityHeaderFilter extends OncePerRequestFilter {

    /**
     * 화면이 인라인 스크립트(th:inline script 블록, onclick)를 사용하므로 script-src 에 'unsafe-inline' 허용.
     * 공통 CSS 의 Google Fonts, 게시판 에디터(CKEditor)의 동영상 임베드 출처만 외부로 허용하고,
     * 그 외 외부 리소스 로딩과 외부로의 폼 전송은 차단한다.
     */
    private static final String CONTENT_SECURITY_POLICY = "default-src 'self'; script-src 'self' 'unsafe-inline'; "
            + "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; img-src 'self' data: blob:; "
            + "font-src 'self' data: https://fonts.gstatic.com; "
            + "frame-src https://www.youtube.com https://player.vimeo.com https://www.dailymotion.com https://open.spotify.com; "
            + "object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Content-Security-Policy", CONTENT_SECURITY_POLICY);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
        if (request.isSecure()) {
            response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }
        filterChain.doFilter(request, response);
    }

    /**
     * 에러 화면(ERROR 디스패치)에도 헤더를 추가한다.
     */
    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

}
