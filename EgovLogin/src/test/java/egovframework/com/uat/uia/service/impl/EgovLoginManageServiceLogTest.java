package egovframework.com.uat.uia.service.impl;

import java.util.stream.Collectors;
import static org.assertj.core.api.Assertions.assertThat;

import egovframework.com.uat.uia.entity.UserInfo;
import egovframework.com.uat.uia.repository.EgovUserInfoRepository;

import egovframework.com.uat.uia.service.LoginVO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

/**
 * egovframework.com.uat.uia.service.impl.EgovLoginManageServiceLogTest
 * <p>
 * Verifies that actionLogin does not expose the password or the stored BCrypt hash to the logs (CWE-532).
 * <p>
 * Logging either value means every login (when DEBUG is enabled) writes credential material
 * to the log file, enabling offline dictionary attacks against it. No log event may contain them.
 *
 * @author EricSeokgon
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
class EgovLoginManageServiceLogTest {

    @Mock
    private EgovUserInfoRepository userInfoRepository;

    @InjectMocks
    private EgovLoginManageServiceImpl service;

    private Logger logger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        logger = (Logger) LoggerFactory.getLogger(EgovLoginManageServiceImpl.class);
        logger.setLevel(Level.DEBUG); // ensure DEBUG events are emitted
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
    }

    private LoginVO loginVO(String userId, String userPw, String userSe) {
        LoginVO vo = new LoginVO();
        vo.setUserId(userId);
        vo.setUserPw(userPw);
        vo.setUserSe(userSe);
        return vo;
    }

    @Test
    @DisplayName("actionLogin must not log the password or its hash (CWE-532)")
    void actionLogin_doesNotLogEncryptedPassword() {
        // given
        String userId = "tester";
        String userPw = "S3cr3t!Passw0rd";
        String storedHash = new BCryptPasswordEncoder().encode(userPw);
        UserInfo user = new UserInfo();
        user.setUserId(userId);
        user.setUserSe("GNR");
        user.setPassword(storedHash);
        user.setEsntlId("USRCNFRM_00000000009");
        when(userInfoRepository.findByUserIdAndUserSe(anyString(), anyString())).thenReturn(Optional.of(user));

        // when: invoke the login flow. Downstream EntityManager access fails fast (not mocked),
        // but the debug log at the top of actionLogin has already fired by then.
        try {
            service.actionLogin(loginVO(userId, userPw, "GNR"));
        } catch (Exception ignored) {
            // expected: NPE from the missing EntityManager, after the log statement under test
        }

        // then
        boolean leaked = appender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .anyMatch(msg -> msg.contains(userPw) || msg.contains(storedHash));

        assertThat(leaked)
                .as("password or hash must not appear in logs (CWE-532). Captured logs: %s",
                        appender.list.stream().map(ILoggingEvent::getFormattedMessage).collect(Collectors.toList()))
                .isFalse();
    }
}
