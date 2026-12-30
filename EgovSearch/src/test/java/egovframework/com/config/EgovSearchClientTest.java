package egovframework.com.config;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.springframework.test.util.ReflectionTestUtils;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

import static org.assertj.core.api.Assertions.assertThat;

class EgovSearchClientTest {
    @Test
    void readsDocumentCountFromGzipResponse() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/articles/_count", exchange -> {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.getResponseHeaders().set("Content-Encoding", "gzip");
            exchange.sendResponseHeaders(200, 0);
            try (var out = new GZIPOutputStream(exchange.getResponseBody())) {
                out.write("""
                        {"count":7,"_shards":{"total":1,"successful":1,"failed":0}}
                        """.getBytes(StandardCharsets.UTF_8));
            }
        });
        server.start();
        try {
            EgovSearchClient config = new EgovSearchClient();
            ReflectionTestUtils.setField(config, "protocol", "http");
            ReflectionTestUtils.setField(config, "url", "127.0.0.1");
            ReflectionTestUtils.setField(config, "port", server.getAddress().getPort());
            OpenSearchClient client = config.openSearchClient();
            try (var transport = client._transport()) {
                assertThat(client.count(request -> request.index("articles")).count()).isEqualTo(7);
            }
        } finally {
            server.stop(0);
        }
    }
}
