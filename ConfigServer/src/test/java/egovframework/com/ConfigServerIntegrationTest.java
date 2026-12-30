package egovframework.com;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {
        "server.address=127.0.0.1", "hsql.enabled=true", "hsql.address=127.0.0.1", "hsql.port=0"
})
class ConfigServerIntegrationTest {

    @Test
    void loadsSharedCodeDataInKorean(@Autowired JdbcTemplate jdbc) {
        String registrationType = jdbc.queryForObject(
                "SELECT CODE_ID_NM FROM COMTCCMMNCODE WHERE CODE_ID = 'COM001'", String.class);
        assertThat(registrationType).isEqualTo("등록구분");
    }

    @Test
    void reportsHealthyWithEmbeddedDatabase(@Autowired TestRestTemplate http) {
        var response = http.getForEntity("/actuator/health", JsonNode.class);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().path("status").asText()).isEqualTo("UP");
    }
}
