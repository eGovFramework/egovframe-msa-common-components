package egovframework.com.config;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 필수 파라미터 누락 등 잘못된 요청 값으로 발생하는 예외를 500 대신 400 으로 응답한다.
 * (예: 필수 키 누락 시 Spring Data findById(null))
 */
@Slf4j
@RestControllerAdvice
public class EgovLoginPolicyExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, InvalidDataAccessApiUsageException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(Exception e, HttpServletRequest request) {
        log.warn("Bad request {} : {}", request.getRequestURI(), e.getMessage());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        body.put("message", "요청 값이 올바르지 않습니다.");
        body.put("path", request.getRequestURI());
        return ResponseEntity.badRequest().body(body);
    }

}
