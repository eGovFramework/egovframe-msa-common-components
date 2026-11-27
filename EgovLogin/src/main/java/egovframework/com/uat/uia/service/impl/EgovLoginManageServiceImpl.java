package egovframework.com.uat.uia.service.impl;

import egovframework.com.uat.uia.entity.Emplyrscrtyestbs;
import egovframework.com.uat.uia.entity.LoginPolicy;
import egovframework.com.uat.uia.entity.UserInfo;
import egovframework.com.uat.uia.repository.EgovLoginPolicyRepository;
import egovframework.com.uat.uia.repository.EgovUserInfoRepository;
import egovframework.com.uat.uia.service.*;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.Duration;

@Service("egovLoginManageService")
@RequiredArgsConstructor
@Slf4j
public class EgovLoginManageServiceImpl extends EgovAbstractServiceImpl implements EgovLoginManageService {

    // 계정 미존재 시에도 BCrypt 비교를 수행해 응답 시간으로 계정 존재 여부가 드러나지 않게 한다
    private static final String DUMMY_HASH = "$2a$10$Lp7.tAhHOaiMIOstQFEQCu0uQZrbJ.i45W2lK7kxL4OJBVLmVG/ve";

    // 로그인 가능한 사용자 상태 (MSATNUSERINFO.USER_STTUS) : P = 승인
    private static final String USER_STTUS_APPROVED = "P";

    private static final String LOGIN_FAIL_KEY = "loginFail:";

    private final EgovUserInfoRepository userInfoRepository; // 사용자정보 (MSATNUSERINFO)
    private final EgovLoginPolicyRepository loginPolicyRepository; // 로그인정책관리
    private final EntityManager entityManager;
    private final RedisTemplate<String, String> tokenRedisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${egov.login.lockMinutes:30}")
    private long lockMinutes;

    @Override
    public LoginDTO actionLogin(LoginVO loginVO) {
        String userId = loginVO.getUserId();
        String userSe = loginVO.getUserSe();
        log.debug("userId = {}, userSe = {}", userId, userSe);

        UserInfo user = userInfoRepository.findByUserIdAndUserSe(userId, userSe).orElse(null);
        boolean matched = passwordEncoder.matches(loginVO.getUserPw(), user == null ? DUMMY_HASH : user.getPassword());
        // 비밀번호가 맞아도 승인(P) 상태가 아닌 계정(승인대기·정지·탈퇴 등)은 로그인할 수 없다.
        if (user == null || !matched || !USER_STTUS_APPROVED.equals(user.getUserSttus())) {
            return null;
        }

        Emplyrscrtyestbs es = entityManager.find(Emplyrscrtyestbs.class, user.getEsntlId());
        String authorCode = es != null && es.getAuthorCode() != null ? es.getAuthorCode() : "";

        return new LoginDTO(
                user.getUserId(),
                user.getUserNm(),
                user.getPassword(),
                "",
                user.getUserEmail(),
                user.getUserSe(),
                "USR".equals(user.getUserSe()) ? user.getOrgnztId() : "",
                user.getEsntlId(),
                "",
                authorCode
        );
    }

    @Override
    public LoginPolicyVO loginPolicy(LoginPolicyVO loginPolicyVO) {
        LoginPolicy loginPolicy = loginPolicyRepository.findById(loginPolicyVO.getEmployerId()).orElse(null);
        if (!ObjectUtils.isEmpty(loginPolicy)) {
            loginPolicyVO.setEmployerId(loginPolicy.getEmployerId());
            loginPolicyVO.setLmttAt(loginPolicy.getLmttAt());
            loginPolicyVO.setIpInfo(loginPolicy.getIpInfo());
        }
        return loginPolicyVO;
    }

    // 로그인 실패 횟수는 Redis 에 보관한다 (MSATNUSERINFO 에 잠금 컬럼 없음, 잠금 시간 경과 시 자동 해제)
    @Override
    public boolean isLocked(LoginVO loginVO, int lockCount) {
        String count = tokenRedisTemplate.opsForValue().get(loginFailKey(loginVO));
        return count != null && Integer.parseInt(count) >= lockCount;
    }

    @Override
    public boolean recordLoginFailure(LoginVO loginVO, int lockCount) {
        String key = loginFailKey(loginVO);
        Long count = tokenRedisTemplate.opsForValue().increment(key);
        tokenRedisTemplate.expire(key, Duration.ofMinutes(lockMinutes));
        return count != null && count >= lockCount;
    }

    @Override
    public void clearLoginFailure(LoginVO loginVO) {
        tokenRedisTemplate.delete(loginFailKey(loginVO));
    }

    private String loginFailKey(LoginVO loginVO) {
        return LOGIN_FAIL_KEY + loginVO.getUserSe() + ":" + loginVO.getUserId();
    }

}
