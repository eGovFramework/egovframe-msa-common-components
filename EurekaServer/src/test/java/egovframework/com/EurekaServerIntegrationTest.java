package egovframework.com;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT, properties = {
        "server.address=127.0.0.1", "eureka.client.enabled=true"
})
class EurekaServerIntegrationTest {

    @Test
    void returnsAnEmptyApplicationListBeforeRegistration(@Autowired TestRestTemplate http) {
        var request = RequestEntity.get("/eureka/apps").accept(MediaType.APPLICATION_JSON).build();
        var response = http.exchange(request, JsonNode.class);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        JsonNode applications = response.getBody().at("/applications/application");
        assertThat(applications.isArray()).isTrue();
        assertThat(applications.size()).isZero();
    }
}
