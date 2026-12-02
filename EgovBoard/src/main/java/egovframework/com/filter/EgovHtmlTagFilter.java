package egovframework.com.filter;

import java.util.HashMap;
import java.util.Collections;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class EgovHtmlTagFilter implements Filter {

    /**
     * 이스케이프하지 않는 파라미터 (요청 경로 → 파라미터명).
     * 에디터(CKEditor) HTML 을 받는 게시글 내용은 서비스에서 허용 태그만 남기도록 정제한다. (EgovBoardServiceImpl)
     */
    private static final Map<String, Set<String>> RAW_PARAMETERS;

    static {
        Map<String, Set<String>> rawParameters = new HashMap<>();
        rawParameters.put("/cop/brd/boardInsert", Collections.singleton("nttCn"));
        rawParameters.put("/cop/brd/boardUpdate", Collections.singleton("nttCn"));
        RAW_PARAMETERS = Collections.unmodifiableMap(rawParameters);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest) {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            Set<String> rawParameterNames = RAW_PARAMETERS.getOrDefault(httpRequest.getServletPath(), Collections.<String>emptySet());
            HttpServletRequest wrappedRequest = new EgovHtmlTagFilterWrapper(httpRequest, rawParameterNames);
            chain.doFilter(wrappedRequest, response);
        } else {
            chain.doFilter(request, response);
        }
    }

}
