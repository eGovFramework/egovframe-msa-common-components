package egovframework.com.config;

import java.util.Collections;
import egovframework.com.security.ownership.OwnershipInterceptor;
import egovframework.com.security.ownership.OwnershipResolver;
import egovframework.com.security.ownership.SqlOwnershipResolver;
import egovframework.com.uss.olp.EgovQestnrPeriodChecker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 설문 리소스 소유권 확인 (등록자만 수정·삭제). 시작된 설문의 문항·항목은 등록자도 수정·삭제할 수 없다.
 */
@Configuration
public class EgovQuestionnaireOwnership implements WebMvcConfigurer {

    private static final String STARTED_MESSAGE_CODE = "fail.qustnrStarted.msg";

    private final OwnershipInterceptor ownershipInterceptor;

    public EgovQuestionnaireOwnership(@Lazy OwnershipInterceptor ownershipInterceptor) {
        this.ownershipInterceptor = ownershipInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(ownershipInterceptor);
    }

    @Bean
    OwnershipResolver qestnrInfoOwnershipResolver(JdbcTemplate jdbcTemplate) {
        return new SqlOwnershipResolver("qestnrInfo",
                "SELECT FRST_REGISTER_ID FROM COMTNQESTNRINFO WHERE QESTNR_ID = ?", Collections.singletonList("qestnrId"), jdbcTemplate);
    }

    @Bean
    OwnershipResolver qustnrTmplatOwnershipResolver(JdbcTemplate jdbcTemplate) {
        return new SqlOwnershipResolver("qustnrTmplat",
                "SELECT FRST_REGISTER_ID FROM COMTNQUSTNRTMPLAT WHERE QUSTNR_TMPLAT_ID = ?", Collections.singletonList("qustnrTmplatId"), jdbcTemplate);
    }

    @Bean
    OwnershipResolver qustnrRespondInfoOwnershipResolver(JdbcTemplate jdbcTemplate) {
        return new SqlOwnershipResolver("qustnrRespondInfo",
                "SELECT FRST_REGISTER_ID FROM COMTNQUSTNRRESPONDINFO WHERE QUSTNR_RESPOND_ID = ?", Collections.singletonList("qustnrRespondId"), jdbcTemplate);
    }

    @Bean
    OwnershipResolver qustnrQesitmOwnershipResolver(JdbcTemplate jdbcTemplate, EgovQestnrPeriodChecker periodChecker) {
        return startedLocked(new SqlOwnershipResolver("qustnrQesitm",
                        "SELECT FRST_REGISTER_ID FROM COMTNQUSTNRQESITM WHERE QUSTNR_QESITM_ID = ?", Collections.singletonList("qustnrQesitmId"), jdbcTemplate),
                "SELECT QUSTNR_TMPLAT_ID, QESTNR_ID FROM COMTNQUSTNRQESITM WHERE QUSTNR_QESITM_ID = ?", "qustnrQesitmId",
                jdbcTemplate, periodChecker);
    }

    @Bean
    OwnershipResolver qustnrIemOwnershipResolver(JdbcTemplate jdbcTemplate, EgovQestnrPeriodChecker periodChecker) {
        return startedLocked(new SqlOwnershipResolver("qustnrIem",
                        "SELECT FRST_REGISTER_ID FROM COMTNQUSTNRIEM WHERE QUSTNR_IEM_ID = ?", Collections.singletonList("qustnrIemId"), jdbcTemplate),
                "SELECT QUSTNR_TMPLAT_ID, QESTNR_ID FROM COMTNQUSTNRIEM WHERE QUSTNR_IEM_ID = ?", "qustnrIemId",
                jdbcTemplate, periodChecker);
    }

    /**
     * 대상이 속한 설문이 시작되었으면 등록자도 수정·삭제할 수 없도록 잠금 사유를 돌려준다.
     */
    private static OwnershipResolver startedLocked(SqlOwnershipResolver delegate, String qestnrSql, String keyName,
                                                   JdbcTemplate jdbcTemplate, EgovQestnrPeriodChecker periodChecker) {
        return new OwnershipResolver() {
            @Override
            public String resource() {
                return delegate.resource();
            }

            @Override
            public Optional<String> findOwnerId(Map<String, ?> keys) {
                return delegate.findOwnerId(keys);
            }

            @Override
            public Optional<String> findLockedMessageCode(Map<String, ?> keys) {
                String id = OwnershipResolver.key(keys, keyName);
                if (id == null) {
                    return Optional.empty();
                }
                boolean started = jdbcTemplate.query(qestnrSql,
                                (rs, rowNum) -> periodChecker.isStarted(rs.getString(1), rs.getString(2)), id)
                        .stream().anyMatch(Boolean::booleanValue);
                return started ? Optional.of(STARTED_MESSAGE_CODE) : Optional.empty();
            }
        };
    }

}
