package egovframework.com.cop.cmy.service.impl;

import java.util.Collections;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import egovframework.com.cop.cmy.service.CommunityDTO;
import egovframework.com.cop.cmy.service.CommunityVO;
import egovframework.com.cop.cmy.service.EgovCommunityService;

/**
 * 커뮤니티 상세는 사용 중인 커뮤니티 회원만 조회한다 (회원이 아니면 조회 불가).
 * 기본 데이터의 기본커뮤니티(CMMNTY_0000000000001) 회원은 webmaster 뿐이다.
 */
@SpringBootTest
@Transactional(readOnly = true)
class EgovCommunityDetailIntegrationTest {

    @Autowired
    EgovCommunityService service;

    @Test
    void onlyMemberCanViewDetail() {
        CommunityVO vo = new CommunityVO();
        vo.setCmmntyId("CMMNTY_0000000000001");

        CommunityDTO byNonMember = service.detail(vo, Collections.singletonMap("uniqId", "USRCNFRM_00000000000")); // TEST1
        CommunityDTO byMember = service.detail(vo, Collections.singletonMap("uniqId", "USRCNFRM_99999999999")); // webmaster

        assertThat(byNonMember).isNull();
        assertThat(byMember).isNotNull();
        assertThat(byMember.getCmmntyId()).isEqualTo("CMMNTY_0000000000001");
    }

    @Test
    void anonymousCannotViewDetail() {
        CommunityVO vo = new CommunityVO();
        vo.setCmmntyId("CMMNTY_0000000000001");

        assertThat(service.detail(vo, Collections.emptyMap())).isNull();
    }

}
