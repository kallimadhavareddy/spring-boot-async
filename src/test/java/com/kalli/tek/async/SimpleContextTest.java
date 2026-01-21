package com.kalli.tek.async;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "controller.timeout.basic=5s",
    "controller.timeout.aggregation=10s",
    "async-factory.default-timeout=10s",
    "async-factory.include-error-details=true",
    "async.processing.delay=100ms",
    "async.processing.timeout=2s",
    "aggregation.timeout=15s",
    "aggregation.include-failed-responses=true"
})
class SimpleContextTest {

    @Test
    void contextLoads() {
        // This test will pass if Spring context loads successfully
        // If it fails, we'll get an IllegalStateException
    }
}
