package egovframework.com.filter;

import java.util.Collections;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import org.apache.commons.text.StringEscapeUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 요청 파라미터 HTML 이스케이프 (rawParameterNames 는 제외)
 */
public class EgovHtmlTagFilterWrapper extends HttpServletRequestWrapper {

    private final Set<String> rawParameterNames;

    public EgovHtmlTagFilterWrapper(HttpServletRequest request) {
        this(request, Collections.<String>emptySet());
    }

    public EgovHtmlTagFilterWrapper(HttpServletRequest request, Set<String> rawParameterNames) {
        super(request);
        this.rawParameterNames = rawParameterNames;
    }

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        return rawParameterNames.contains(name) ? value : sanitize(value);
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null || rawParameterNames.contains(name)) {
            return values;
        }
        for (int i = 0; i < values.length; i++) {
            values[i] = sanitize(values[i]);
        }
        return values;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> parameterMap = super.getParameterMap();
        Map<String, String[]> sanitizedMap = new HashMap<>();
        parameterMap.forEach((key, value) -> {
            if (rawParameterNames.contains(key)) {
                sanitizedMap.put(key, value);
                return;
            }
            String[] sanitizedValues = new String[value.length];
            for (int i = 0; i < value.length; i++) {
                sanitizedValues[i] = sanitize(value[i]);
            }
            sanitizedMap.put(key, sanitizedValues);
        });
        return sanitizedMap;
    }

    private String sanitize(String value) {
        if (value == null) {
            return null;
        }
        return StringEscapeUtils.escapeHtml4(value);
    }

}
