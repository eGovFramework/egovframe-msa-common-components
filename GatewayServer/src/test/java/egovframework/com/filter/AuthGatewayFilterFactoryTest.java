package egovframework.com.filter;

import egovframework.com.config.GatewayJwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class AuthGatewayFilterFactoryTest {

    @Test
    void getParamFromPathReturnsLoginCategoryForLoginPolicyPath() {
        AuthGatewayFilterFactory filterFactory = new AuthGatewayFilterFactory(
                WebClient.builder(), mock(GatewayJwtProvider.class));

        String pathCode = ReflectionTestUtils.invokeMethod(
                filterFactory, "getParamFromPath", "/uat/uap/main");

        assertThat(pathCode).isEqualTo("1");
    }

    @Test
    void isStaticResourceRejectsPathParameterAndTraversal() {
        AuthGatewayFilterFactory filterFactory = new AuthGatewayFilterFactory(
                WebClient.builder(), mock(GatewayJwtProvider.class));

        assertThat(isStatic(filterFactory, "/sec/ram/css/egovframe.css")).isTrue();
        assertThat(isStatic(filterFactory, "/cop/brd/ckeditor5_simple/ckeditor5.js")).isTrue();
        assertThat(isStatic(filterFactory, "/sec/ram/EgovAuthorList;x.css")).isFalse();
        assertThat(isStatic(filterFactory, "/sec/ram/css/../EgovAuthorList.js")).isFalse();
        assertThat(isStatic(filterFactory, "/sec/ram/EgovAuthorList.js")).isFalse();
    }

    private Boolean isStatic(AuthGatewayFilterFactory filterFactory, String path) {
        return ReflectionTestUtils.invokeMethod(filterFactory, "isStaticResource", path);
    }
}
