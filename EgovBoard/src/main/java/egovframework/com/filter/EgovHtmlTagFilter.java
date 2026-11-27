package egovframework.com.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class EgovHtmlTagFilter implements Filter {

    /**
     * 이스케이프하지 않는 파라미터 (요청 경로 → 파라미터명).
     * 에디터(CKEditor) HTML 을 받는 게시글 내용은 서비스에서 허용 태그만 남기도록 정제한다. (EgovBoardServiceImpl)
     */
    private static final Map<String, Set<String>> RAW_PARAMETERS = Map.of(
            "/cop/brd/boardInsert", Set.of("nttCn"),
            "/cop/brd/boardUpdate", Set.of("nttCn")
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest httpRequest) {
            Set<String> rawParameterNames = RAW_PARAMETERS.getOrDefault(httpRequest.getServletPath(), Set.of());
            HttpServletRequest wrappedRequest = new EgovHtmlTagFilterWrapper(httpRequest, rawParameterNames);
            chain.doFilter(wrappedRequest, response);
        } else {
            chain.doFilter(request, response);
        }
    }

}
