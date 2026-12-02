package egovframework.com.config;

import org.springframework.boot.web.servlet.server.CookieSameSiteSupplier;
import org.egovframe.rte.fdl.cmmn.trace.LeaveaTrace;
import org.egovframe.rte.fdl.cmmn.trace.handler.DefaultTraceHandler;
import org.egovframe.rte.fdl.cmmn.trace.handler.TraceHandler;
import org.egovframe.rte.fdl.cmmn.trace.manager.DefaultTraceHandleManager;
import org.egovframe.rte.fdl.cmmn.trace.manager.TraceHandlerService;
import org.egovframe.rte.ptl.reactive.validation.EgovValidation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;

import javax.validation.Validator;

@Configuration
public class EgovQuestionnaireCommon {

    @Bean
    ReloadableResourceBundleMessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames(
                "classpath:/messages/egovframework/com/message-common",
                "classpath:/messages/egovframework/com/cmm/message",
                "classpath:/messages/egovframework/com/uss/olp/qim/message",
                "classpath:/messages/egovframework/com/uss/olp/qmc/message",
                "classpath:/messages/egovframework/com/uss/olp/qqm/message",
                "classpath:/messages/egovframework/com/uss/olp/qri/message",
                "classpath:/messages/egovframework/com/uss/olp/qrm/message",
                "classpath:/messages/egovframework/com/uss/olp/qtm/message",
                "classpath:/org/egovframe/rte/fdl/idgnr/messages/idgnr"
        );
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setCacheSeconds(60);
        return messageSource;
    }

    @Bean
    MessageSourceAccessor messageSourceAccessor() {
        return new MessageSourceAccessor(messageSource());
    }

    @Bean
    CookieSameSiteSupplier egovLangCookieSameSiteSupplier() {
        // 언어 쿠키 SameSite=Strict (Spring 5.3 CookieLocaleResolver 는 SameSite 미지원 → 서블릿 컨테이너 레벨 지정)
        return CookieSameSiteSupplier.ofStrict().whenHasName("EGOV_LANG");
    }

    @Bean
    CookieLocaleResolver localeResolver() {
        // 서비스 간 세션을 공유하지 않으므로 언어 선택은 Gateway 동일 출처 쿠키로 유지 (헤더 ?language=)
        CookieLocaleResolver localeResolver = new CookieLocaleResolver();
        localeResolver.setCookieName("EGOV_LANG");
        localeResolver.setCookieHttpOnly(true);
        return localeResolver;
    }

    @Bean
    EgovValidation egovValidation(Validator validator) { return new EgovValidation(validator); }

    @Bean
    DefaultTraceHandleManager traceHandlerService() {
        DefaultTraceHandleManager defaultTraceHandleManager = new DefaultTraceHandleManager();
        defaultTraceHandleManager.setReqExpMatcher(antPathMatcher());
        defaultTraceHandleManager.setPatterns(new String[]{"*"});
        defaultTraceHandleManager.setHandlers(new TraceHandler[]{defaultTraceHandler()});
        return defaultTraceHandleManager;
    }

    @Bean
    LeaveaTrace leaveaTrace() {
        LeaveaTrace leaveaTrace = new LeaveaTrace();
        leaveaTrace.setTraceHandlerServices(new TraceHandlerService[]{traceHandlerService()});
        return leaveaTrace;
    }

    @Bean
    AntPathMatcher antPathMatcher() {
        return new AntPathMatcher();
    }

    @Bean
    DefaultTraceHandler defaultTraceHandler() {
        return new DefaultTraceHandler();
    }

}
