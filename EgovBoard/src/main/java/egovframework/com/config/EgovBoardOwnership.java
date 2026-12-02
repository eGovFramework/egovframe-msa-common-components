package egovframework.com.config;

import java.util.Collections;
import java.util.Arrays;
import egovframework.com.security.ownership.OwnershipInterceptor;
import egovframework.com.security.ownership.OwnershipResolver;
import egovframework.com.security.ownership.SqlOwnershipResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 협업 리소스 소유권 확인 (게시판·블로그·커뮤니티·게시글은 등록자만 수정·삭제)
 */
@Configuration
public class EgovBoardOwnership implements WebMvcConfigurer {

    private final OwnershipInterceptor ownershipInterceptor;

    public EgovBoardOwnership(@Lazy OwnershipInterceptor ownershipInterceptor) {
        this.ownershipInterceptor = ownershipInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(ownershipInterceptor);
    }

    /**
     * 게시판(일반·블로그·커뮤니티 게시판 공통)
     */
    @Bean
    OwnershipResolver bbsMasterOwnershipResolver(JdbcTemplate jdbcTemplate) {
        return new SqlOwnershipResolver("bbsMaster",
                "SELECT FRST_REGISTER_ID FROM COMTNBBSMASTER WHERE BBS_ID = ?", Collections.singletonList("bbsId"), jdbcTemplate);
    }

    @Bean
    OwnershipResolver blogOwnershipResolver(JdbcTemplate jdbcTemplate) {
        return new SqlOwnershipResolver("blog",
                "SELECT FRST_REGISTER_ID FROM COMTNBLOG WHERE BLOG_ID = ?", Collections.singletonList("blogId"), jdbcTemplate);
    }

    @Bean
    OwnershipResolver communityOwnershipResolver(JdbcTemplate jdbcTemplate) {
        return new SqlOwnershipResolver("community",
                "SELECT FRST_REGISTER_ID FROM COMTNCMMNTY WHERE CMMNTY_ID = ?", Collections.singletonList("cmmntyId"), jdbcTemplate);
    }

    /**
     * 게시글. 익명 게시글은 작성자 식별자가 고정 문자열이라 본인 확인이 되지 않는다.
     */
    @Bean
    OwnershipResolver boardOwnershipResolver(JdbcTemplate jdbcTemplate) {
        return new SqlOwnershipResolver("board",
                "SELECT FRST_REGISTER_ID FROM COMTNBBS WHERE BBS_ID = ? AND NTT_ID = ? AND USE_AT = 'Y' "
                        + "AND FRST_REGISTER_ID <> 'annoymous'",
                Arrays.asList("bbsId", "nttId"), jdbcTemplate);
    }

}
