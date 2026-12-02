package egovframework.com.security.ownership;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 등록자만 호출할 수 있는 컨트롤러 메서드 표시 (수정 화면·수정·삭제).
 * {@link OwnershipInterceptor} 가 요청 파라미터로 대상 리소스를 찾아 로그인 사용자가 등록자인지 확인한다.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OwnerCheck {

    /**
     * 소유권 확인 대상 리소스 ({@link OwnershipResolver#resource()})
     */
    String value();

}
