package egovframework.com.security.ownership;

import egovframework.com.security.GatewayUserContextResolver;
import javax.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 수정·삭제 버튼 클릭 시 화면에서 등록자 여부와 수정·삭제 가능 상태를 확인하는 API.
 * 각 컴포넌트 경로 하위(예: /cop/bls/ownershipCheck, /uss/olp/qmc/ownershipCheck)로 제공하여 Gateway 의 URL 권한을 그대로 적용받는다.
 */
@RestController
@RequiredArgsConstructor
public class EgovOwnershipCheckController {

    private final OwnershipVerifier ownershipVerifier;
    private final GatewayUserContextResolver gatewayUserContextResolver;
    private final MessageSource messageSource;

    @PostMapping({"/{module}/{component}/ownershipCheck", "/{module}/{group}/{component}/ownershipCheck"})
    public ResponseEntity<?> ownershipCheck(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Object resource = body.get("resource");
        if (!(resource instanceof String) || !ownershipVerifier.supports((String) resource)) {
            throw new IllegalArgumentException("Unknown ownership resource: " + resource);
        }
        String name = (String) resource;
        String uniqId = gatewayUserContextResolver.resolve(request).get("uniqId");
        Optional<String> deniedMessageCode = ownershipVerifier.findDeniedMessageCode(name, body, uniqId);

        Map<String, Object> response = new HashMap<>();
        response.put("owner", !deniedMessageCode.isPresent());
        deniedMessageCode.ifPresent(code ->
                response.put("message", messageSource.getMessage(code, null, LocaleContextHolder.getLocale())));
        return ResponseEntity.ok(response);
    }

}
