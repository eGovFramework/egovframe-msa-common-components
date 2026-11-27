package egovframework.com.security.ownership;

import org.springframework.util.ObjectUtils;

import java.util.Map;
import java.util.Optional;

/**
 * 리소스의 등록자 조회. 리소스를 소유한 서비스가 빈으로 등록한다.
 */
public interface OwnershipResolver {

    static String key(Map<String, ?> keys, String name) {
        Object value = keys.get(name);
        return ObjectUtils.isEmpty(value) ? null : String.valueOf(value).trim();
    }

    /**
     * 리소스 이름 ({@link OwnerCheck#value()}, 소유권 확인 요청의 resource 값)
     */
    String resource();

    /**
     * 요청 값(요청 파라미터 또는 소유권 확인 요청 본문)으로 등록자 고유ID 를 조회한다. 대상이 없으면 빈 값.
     */
    Optional<String> findOwnerId(Map<String, ?> keys);

    /**
     * 등록자라도 수정·삭제할 수 없는 상태(예: 시작된 설문의 문항)이면 안내메시지 코드. 기본은 제한 없음.
     */
    default Optional<String> findLockedMessageCode(Map<String, ?> keys) {
        return Optional.empty();
    }

}
