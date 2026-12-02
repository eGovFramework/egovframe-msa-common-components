package egovframework.com.config;

import egovframework.com.filter.EgovHtmlTagFilter;
import egovframework.com.filter.EgovSecurityHeaderFilter;
import org.springframework.core.Ordered;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EgovQuestionnaireFilter {

    @Bean
    FilterRegistrationBean<EgovHtmlTagFilter> egovHtmlTagFilter() {
        FilterRegistrationBean<EgovHtmlTagFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new EgovHtmlTagFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(1);
        return registrationBean;
    }

    @Bean
    FilterRegistrationBean<EgovSecurityHeaderFilter> securityHeaderFilter() {
        FilterRegistrationBean<EgovSecurityHeaderFilter> registration = new FilterRegistrationBean<>(new EgovSecurityHeaderFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

}
