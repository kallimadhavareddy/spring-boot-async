package com.kalli.tek.async;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AsyncResponseFactoryTest {

    private AsyncResponseFactory factory;

    @BeforeEach
    void setUp() {
        factory = new AsyncResponseFactory();
        ReflectionTestUtils.setField(factory, "defaultTimeout", Duration.ofSeconds(5));
        ReflectionTestUtils.setField(factory, "includeErrorDetails", true);
    }

    @Test
    void testCreate_WithTimeoutAndExecutor_Success() throws Exception {
        // Arrange
        String expectedResult = "test result";
        Consumer<DeferredResult<String>> executor = deferredResult -> {
            deferredResult.setResult(expectedResult);
        };

        // Act
        DeferredResult<String> result = factory.create(1000L, executor);

        // Assert
        assertNotNull(result);
        assertTrue(result.hasResult());
        assertEquals(expectedResult, result.getResult());
    }

    @Test
    void testCreate_WithTimeoutAndExecutor_Exception() throws Exception {
        // Arrange
        Consumer<DeferredResult<String>> executor = deferredResult -> {
            throw new RuntimeException("Test exception");
        };

        // Act
        DeferredResult<String> result = factory.create(1000L, executor);

        // Wait for processing
        Thread.sleep(100);

        // Assert
        assertNotNull(result);
        assertTrue(result.hasResult());
        Object resultValue = result.getResult();
        assertTrue(resultValue.toString().contains("Test exception"));
    }

    @Test
    void testCreate_WithDefaultTimeout() throws Exception {
        // Arrange
        String expectedResult = "test result";
        Consumer<DeferredResult<String>> executor = deferredResult -> {
            deferredResult.setResult(expectedResult);
        };

        // Act
        DeferredResult<String> result = factory.create(executor);

        // Assert
        assertNotNull(result);
        assertTrue(result.hasResult());
        assertEquals(expectedResult, result.getResult());
    }

    @Test
    void testCreateWithDefaultTimeout() throws Exception {
        // Arrange
        String expectedResult = "test result";
        Consumer<DeferredResult<String>> executor = deferredResult -> {
            deferredResult.setResult(expectedResult);
        };

        // Act
        DeferredResult<String> result = factory.createWithDefaultTimeout(executor);

        // Assert
        assertNotNull(result);
        assertTrue(result.hasResult());
        assertEquals(expectedResult, result.getResult());
    }

    @Test
    void testConfigurationGetters() {
        // Test that configuration getters work
        long defaultTimeout = factory.getDefaultTimeoutMs();
        boolean includeErrorDetails = factory.isIncludeErrorDetails();
        
        assertTrue(defaultTimeout > 0);
        assertTrue(includeErrorDetails);
    }

    @Test
    void testCreate_GenericType() throws Exception {
        // Arrange
        Integer expectedResult = 42;
        Consumer<DeferredResult<Integer>> executor = deferredResult -> {
            deferredResult.setResult(expectedResult);
        };

        // Act
        DeferredResult<Integer> result = factory.create(1000L, executor);

        // Assert
        assertNotNull(result);
        assertTrue(result.hasResult());
        assertEquals(expectedResult, result.getResult());
    }

    @Test
    void testCreate_ExecutorThrowsException() throws Exception {
        // Arrange
        Consumer<DeferredResult<String>> executor = deferredResult -> {
            throw new IllegalStateException("Test illegal state");
        };

        // Act
        DeferredResult<String> result = factory.create(1000L, executor);

        // Wait for processing
        Thread.sleep(100);

        // Assert
        assertNotNull(result);
        assertTrue(result.hasResult());
        Object resultValue = result.getResult();
        assertTrue(resultValue.toString().contains("SETUP_ERROR"));
        assertTrue(resultValue.toString().contains("Test illegal state"));
    }
}
