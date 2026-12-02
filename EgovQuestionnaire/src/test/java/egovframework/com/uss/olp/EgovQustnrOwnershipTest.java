package egovframework.com.uss.olp;

import java.util.Collections;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import egovframework.com.security.ownership.OwnershipVerifier;
import egovframework.com.uss.olp.qmc.service.EgovQestnrInfoService;
import egovframework.com.uss.olp.qmc.service.QestnrInfoVO;
import egovframework.com.uss.olp.qtm.service.EgovQustnrTmplatService;
import egovframework.com.uss.olp.qtm.service.QustnrTmplatVO;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * 설문 등록자 확인 : 요청 단계(OwnershipVerifier, @OwnerCheck)와 서비스 단계(assertOwner) 모두 등록자만 허용한다.
 * 기본 데이터의 설문(QMANAGE_000000000001)·템플릿(QTMPLA_0000000000001) 등록자는 webmaster(USRCNFRM_99999999999).
 */
@SpringBootTest
@Transactional
class EgovQustnrOwnershipTest {

    private static final String OWNER = "USRCNFRM_99999999999";
    private static final String OTHER = "USRCNFRM_00000000000";
    private static final String TMPLAT_ID = "QTMPLA_0000000000001";
    private static final String QESTNR_ID = "QMANAGE_000000000001";

    @Autowired
    private OwnershipVerifier ownershipVerifier;

    @Autowired
    @Qualifier("qmcEgovQestnrInfoService")
    private EgovQestnrInfoService qestnrInfoService;

    @Autowired
    @Qualifier("qtmEgovQustnrTmplatService")
    private EgovQustnrTmplatService qustnrTmplatService;

    @Autowired
    private EgovQestnrPeriodChecker periodChecker;

    @Test
    void verifierAllowsOnlyRegistrant() {
        Map<String, String> keys = Collections.singletonMap("qestnrId", QESTNR_ID);
        assertThat(ownershipVerifier.findDeniedMessageCode("qestnrInfo", keys, OWNER)).isEmpty();
        assertThat(ownershipVerifier.findDeniedMessageCode("qestnrInfo", keys, OTHER))
                .contains(OwnershipVerifier.NOT_OWNER_MESSAGE_CODE);
        assertThat(ownershipVerifier.findDeniedMessageCode("qestnrInfo", keys, null))
                .contains(OwnershipVerifier.NOT_OWNER_MESSAGE_CODE);
    }

    @Test
    void serviceRejectsUpdateAndDeleteByOtherUser() {
        QestnrInfoVO qestnrInfoVO = new QestnrInfoVO();
        qestnrInfoVO.setQustnrTmplatId(TMPLAT_ID);
        qestnrInfoVO.setQestnrId(QESTNR_ID);
        Map<String, String> other = Collections.singletonMap("uniqId", OTHER);

        assertThatThrownBy(() -> qestnrInfoService.update(qestnrInfoVO, other))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("권한");
        assertThatThrownBy(() -> qestnrInfoService.delete(qestnrInfoVO, other))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("권한");

        QustnrTmplatVO qustnrTmplatVO = new QustnrTmplatVO();
        qustnrTmplatVO.setQustnrTmplatId(TMPLAT_ID);
        assertThatThrownBy(() -> qustnrTmplatService.delete(qustnrTmplatVO, other))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("권한");
    }

    @Test
    void serviceRejectsDetailAndImageByOtherUser() {
        QustnrTmplatVO qustnrTmplatVO = new QustnrTmplatVO();
        qustnrTmplatVO.setQustnrTmplatId(TMPLAT_ID);
        Map<String, String> other = Collections.singletonMap("uniqId", OTHER);

        assertThatThrownBy(() -> qustnrTmplatService.detail(qustnrTmplatVO, other))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("권한");
        assertThat(qustnrTmplatService.detail(qustnrTmplatVO, Collections.singletonMap("uniqId", OWNER))).isNotNull();
        // 템플릿 이미지는 목록 화면에 함께 표시되므로 로그인 사용자면 조회할 수 있다.
        assertThat(qustnrTmplatService.getImage(TMPLAT_ID, other)).isNotEmpty();
        assertThatThrownBy(() -> qustnrTmplatService.getImage(TMPLAT_ID, Collections.emptyMap()))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("인증");
    }

    @Test
    void startedQuestionnaireLocksItems() {
        // 기본 설문 기간 2026-05-01 ~ 2026-05-31 : 시작됨
        assertThat(periodChecker.isStarted(TMPLAT_ID, QESTNR_ID)).isTrue();
        assertThat(ownershipVerifier.findDeniedMessageCode("qustnrQesitm",
                Collections.singletonMap("qustnrQesitmId", "QQESTN_0000000000001"), OWNER)).contains("fail.qustnrStarted.msg");
        assertThat(ownershipVerifier.findDeniedMessageCode("qustnrIem",
                Collections.singletonMap("qustnrIemId", "QESITM_0000000000001"), OWNER)).contains("fail.qustnrStarted.msg");
    }

}
