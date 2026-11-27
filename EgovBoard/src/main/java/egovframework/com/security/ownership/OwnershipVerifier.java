package egovframework.com.security.ownership;

import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 로그인 사용자(Gateway 가 서명한 X-UNIQ-ID)가 리소스의 등록자인지, 수정·삭제할 수 있는 상태인지 확인한다.
 */
@Component
public class OwnershipVerifier {

    public static final String NOT_OWNER_MESSAGE_CODE = "fail.ownership.msg";

    private final Map<String, OwnershipResolver> resolvers;

    public OwnershipVerifier(List<OwnershipResolver> resolvers) {
        this.resolvers = resolvers.stream()
                .collect(Collectors.toMap(OwnershipResolver::resource, Function.identity()));
    }

    public boolean supports(String resource) {
        return resource != null && resolvers.containsKey(resource);
    }

    /**
     * @return 수정·삭제할 수 없으면 안내메시지 코드(등록자 아님: fail.ownership.msg, 그 외 리소스별 잠금 사유), 가능하면 빈 값
     */
    public Optional<String> findDeniedMessageCode(String resource, Map<String, ?> keys, String uniqId) {
        OwnershipResolver resolver = resolvers.get(resource);
        if (resolver == null) {
            throw new IllegalArgumentException("Unknown ownership resource: " + resource);
        }
        boolean owner = !ObjectUtils.isEmpty(uniqId) && resolver.findOwnerId(keys)
                .map(ownerId -> Objects.equals(uniqId, ownerId))
                .orElse(false);
        if (!owner) {
            return Optional.of(NOT_OWNER_MESSAGE_CODE);
        }
        return resolver.findLockedMessageCode(keys);
    }

}
