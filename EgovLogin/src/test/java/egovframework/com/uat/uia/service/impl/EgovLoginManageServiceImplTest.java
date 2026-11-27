package egovframework.com.uat.uia.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import egovframework.com.uat.uia.service.EgovLoginManageService;
import egovframework.com.uat.uia.service.LoginDTO;
import egovframework.com.uat.uia.service.LoginVO;
import lombok.extern.slf4j.Slf4j;

@SpringBootTest
@Transactional
@Slf4j
class EgovLoginManageServiceImplTest {

	@Autowired
	EgovLoginManageService egovLoginManageService;

	@Test
	void actionLogin() {
		// given
		LoginVO loginVO = new LoginVO();

		loginVO.setUserSe("USR");
		loginVO.setUserId("TEST1");
		loginVO.setUserPw("rhdxhd12");

		// when
		LoginDTO loginDTO = egovLoginManageService.actionLogin(loginVO);

		// then
		assertThat(loginDTO).isNotNull();

		assertThat(loginDTO.getUserSe()).isEqualTo(loginVO.getUserSe());
		assertThat(loginDTO.getId()).isEqualTo(loginVO.getUserId());

		log.debug("loginDTO, loginVO");
		log.debug("getUserSe={}, {}", loginDTO.getUserSe(), loginVO.getUserSe());
		log.debug("getId={},{}", loginDTO.getId(), loginVO.getUserId());
	}

	@jakarta.persistence.PersistenceContext
	jakarta.persistence.EntityManager entityManager;

	@Test
	void actionLoginRejectsNotApprovedUser() {
		// given : 승인(P) 이외 상태로 변경 (테스트 종료 시 롤백)
		entityManager.createNativeQuery("UPDATE MSATNUSERINFO SET USER_STTUS = 'A' WHERE USER_ID = 'TEST1'").executeUpdate();
		entityManager.clear();

		LoginVO loginVO = new LoginVO();
		loginVO.setUserSe("USR");
		loginVO.setUserId("TEST1");
		loginVO.setUserPw("rhdxhd12");

		// when, then : 비밀번호가 맞아도 로그인할 수 없다
		assertThat(egovLoginManageService.actionLogin(loginVO)).isNull();
	}

}
