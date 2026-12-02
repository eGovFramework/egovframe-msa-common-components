package egovframework.com.security.ownership;

import org.springframework.util.StreamUtils;
import egovframework.com.security.GatewayUserContextResolver;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * {@link OwnerCheck} 컨트롤러 메서드 실행 전 등록자 여부를 확인한다.
 * 화면 요청은 권한 없음 화면(403), API 요청은 안내메시지(JSON, 403)로 응답한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OwnershipInterceptor implements HandlerInterceptor {

    private final OwnershipVerifier ownershipVerifier;
    private final GatewayUserContextResolver gatewayUserContextResolver;
    private final MessageSource messageSource;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        OwnerCheck ownerCheck = handlerMethod.getMethodAnnotation(OwnerCheck.class);
        if (ownerCheck == null) {
            return true;
        }

        String uniqId;
        try {
            uniqId = gatewayUserContextResolver.resolve(request).get("uniqId");
        } catch (IllegalStateException e) {
            uniqId = null;
        }
        Map<String, String> keys = new HashMap<>();
        request.getParameterMap().forEach((name, values) -> {
            if (values != null && values.length > 0) {
                keys.put(name, values[0]);
            }
        });
        Optional<String> deniedMessageCode = ownershipVerifier.findDeniedMessageCode(ownerCheck.value(), keys, uniqId);
        if (!deniedMessageCode.isPresent()) {
            return true;
        }

        log.warn("Ownership denied {}", request.getRequestURI());
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        if (String.class.equals(handlerMethod.getMethod().getReturnType())) {
            // 화면 요청(POST)은 정적 리소스로 forward 할 수 없으므로 권한 없음 화면을 직접 응답한다
            response.setContentType(MediaType.TEXT_HTML_VALUE);
            response.setCharacterEncoding("UTF-8");
            try (InputStream page = new ClassPathResource("static/error/403.html").getInputStream()) {
                StreamUtils.copy(page, response.getOutputStream());
            }
            return false;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("status", "forbidden");
        body.put("message", messageSource.getMessage(deniedMessageCode.get(), null, LocaleContextHolder.getLocale()));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), body);
        return false;
    }

}
