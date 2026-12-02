package egovframework.com.uat.uia.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import egovframework.com.uat.uia.service.EgovLoginManageService;
import egovframework.com.uat.uia.service.LoginPolicyVO;
import egovframework.com.uat.uia.service.LoginVO;

/**
 * 로그인정책 IP 제한 : 제한여부(LMTT_AT)가 Y 이면 정책에 등록한 IP 이외에서의 로그인을 차단한다. (공통컴포넌트 EgovLoginPolicyFilter 와 동일)
 * 로그인 실패 잠금(egov.login.lock)을 꺼도 IP 제한은 적용한다.
 */
class EgovLoginManageAPIControllerIpPolicyTest {

    private static final String POLICY_IP = "10.0.0.5";

    private EgovLoginManageService service;
    private EgovLoginManageAPIController controller;
    private ReloadableResourceBundleMessageSource messageSource;
    private LoginVO loginVO;

    @BeforeEach
    void setUp() {
        service = mock(EgovLoginManageService.class);
        // getMessage 는 final 이라 mock 할 수 없으므로 실제 메시지 파일을 읽는다.
        messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages/egovframework/com/message-common");
        messageSource.setDefaultEncoding("UTF-8");
        controller = new EgovLoginManageAPIController(service, null, messageSource, null, null, null);
        ReflectionTestUtils.setField(controller, "lock", "true");
        ReflectionTestUtils.setField(controller, "lockCount", "5");
        loginVO = new LoginVO();
        loginVO.setUserId("TEST1");
    }

    private void policy(String lmttAt) {
        LoginPolicyVO policy = new LoginPolicyVO();
        policy.setEmployerId("TEST1");
        policy.setIpInfo(POLICY_IP);
        policy.setLmttAt(lmttAt);
        when(service.loginPolicy(any())).thenReturn(policy);
    }

    private static MockHttpServletRequest requestFrom(String ip) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addPreferredLocale(Locale.KOREAN);
        request.setRemoteAddr(ip);
        return request;
    }

    @Test
    void blocksLoginFromOtherIp() {
        policy("Y");
        Map<String, Object> result = controller.loginIncorrect(loginVO, requestFrom("10.0.0.9"));
        assertThat(result).containsEntry("status", "loginFailure")
                .containsEntry("errors", messageSource.getMessage("fail.common.login.ip", null, Locale.KOREAN));
    }

    @Test
    void allowsLoginFromRegisteredIp() {
        policy("Y");
        assertThat(controller.loginIncorrect(loginVO, requestFrom(POLICY_IP))).isEmpty();
    }

    @Test
    void ignoresPolicyWhenRestrictionIsOff() {
        policy("N");
        assertThat(controller.loginIncorrect(loginVO, requestFrom("10.0.0.9"))).isEmpty();
    }

    @Test
    void lockedAccountIsBlockedFromAnyIp() {
        policy("N");
        when(service.isLocked(any(), anyInt())).thenReturn(true);
        assertThat(controller.loginIncorrect(loginVO, requestFrom("10.0.0.9"))).containsEntry("status", "loginFailure");
        assertThat(String.valueOf(controller.loginIncorrect(loginVO, requestFrom("10.0.0.9")).get("errors"))).isNotBlank();
    }

    @Test
    void lockDisabledStillAppliesIpRestriction() {
        ReflectionTestUtils.setField(controller, "lock", "false");
        policy("Y");
        assertThat(controller.loginIncorrect(loginVO, requestFrom("10.0.0.9"))).containsEntry("status", "loginFailure");
        // 계정 잠금은 확인하지 않는다
        assertThat(controller.loginIncorrect(loginVO, requestFrom(POLICY_IP))).isEmpty();
        verify(service, never()).isLocked(any(), anyInt());
    }
}
