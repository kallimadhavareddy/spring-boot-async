package com.kalli.tek.async;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "async.processing.delay=100ms",
    "controller.timeout.basic=2s",
    "controller.timeout.aggregation=3s"
})
@Disabled("Integration tests require running application on port 8080")
class AsyncIntegrationTest {

    @Test
    void testHealthEndpoint() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:8080")
                .build();

        client.get()
                .uri("/api/async/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("Async controller is healthy");
    }

    @Test
    void testBasicAsyncEndpoint() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:8080")
                .build();

        client.get()
                .uri("/api/async/basic")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("Async processing finished");
    }

    @Test
    void testAnnotationEndpoint() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:8080")
                .build();

        client.get()
                .uri("/api/async/annotation")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("@Async processing finished");
    }

    @Test
    void testAggregationEndpoint() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:8080")
                .build();

        client.get()
                .uri("/api/async/aggregation")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).value(body -> {
                    // Verify the response contains expected data
                    assertNotNull(body);
                    assertTrue(body.contains("exchangeRateResponse"));
                    assertTrue(body.contains("headerResponse"));
                    assertTrue(body.contains("user"));
                });
    }
}
