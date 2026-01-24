package com.kalli.tek.async.service;

import com.kalli.tek.async.data.FinalResponse;
import com.kalli.tek.async.data.HeaderResponse;
import com.kalli.tek.async.data.User;
import com.kalli.tek.async.data.ExchangeRateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class AsyncServiceTest {

    @Mock
    private AggregationService aggregationService;

    @Mock
    private Executor executor;

    @InjectMocks
    private AsyncService asyncService;

    @BeforeEach
    void setUp() {
        // Set up test configuration
        ReflectionTestUtils.setField(asyncService, "processingDelay", Duration.ofMillis(100));
        ReflectionTestUtils.setField(asyncService, "processingTimeout", Duration.ofSeconds(5));
        ReflectionTestUtils.setField(asyncService, "executor", executor);
        
        // Mock executor to execute immediately for all tests
        lenient().doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(executor).execute(any(Runnable.class));
    }

    @Test
    void testProcessAsync_Success() throws Exception {
        // Arrange
        DeferredResult<String> deferredResult = new DeferredResult<>();

        // Act
        asyncService.processAsync(deferredResult);

        // Wait for processing
        Thread.sleep(200);

        // Assert
        assertTrue(deferredResult.hasResult());
        assertEquals("Async processing finished", deferredResult.getResult());
    }

    @Test
    void testProcessAsync_WithNullDeferredResult() {
        // Act & Assert
        assertDoesNotThrow(() -> asyncService.processAsync(null));
    }

    @Test
    void testProcessAsyncWithAnnotation_Success() throws Exception {
        // Act
        CompletableFuture<String> result = asyncService.processAsyncWithAnnotation();

        // Wait for the async processing to complete (it uses real Thread.sleep)
        String response = result.get(5, TimeUnit.SECONDS);

        // Assert
        assertEquals("@Async processing finished", response);
        assertNotNull(response);
    }

    @Test
    void testAggregateResults_Success() throws Exception {
        // Arrange
        DeferredResult<FinalResponse> deferredResult = new DeferredResult<>();
        FinalResponse expectedResponse = createTestFinalResponse();

        when(aggregationService.aggregateResults())
                .thenReturn(CompletableFuture.completedFuture(expectedResponse));

        // Act
        asyncService.aggregateResults(deferredResult);

        // Wait for processing
        Thread.sleep(200);

        // Assert
        assertTrue(deferredResult.hasResult());
        assertEquals(expectedResponse, deferredResult.getResult());

        // Verify aggregation service was called
        verify(aggregationService, times(1)).aggregateResults();
    }

    @Test
    void testAggregateResults_WithException() throws Exception {
        // Arrange
        DeferredResult<FinalResponse> deferredResult = new DeferredResult<>();

        when(aggregationService.aggregateResults())
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Test exception")));

        // Act
        asyncService.aggregateResults(deferredResult);

        // Wait for processing
        Thread.sleep(200);

        // Assert
        assertTrue(deferredResult.hasResult());
        Object result = deferredResult.getResult();
        assertTrue(result.toString().contains("Test exception"));

        // Verify aggregation service was called
        verify(aggregationService, times(1)).aggregateResults();
    }

    @Test
    void testProcessAsync_WithDifferentTimeouts() throws Exception {
        // Arrange
        ReflectionTestUtils.setField(asyncService, "processingDelay", Duration.ofMillis(50));
        DeferredResult<String> deferredResult = new DeferredResult<>();

        // Act
        asyncService.processAsync(deferredResult);

        // Wait for processing
        Thread.sleep(100);

        // Assert
        assertTrue(deferredResult.hasResult());
        assertEquals("Async processing finished", deferredResult.getResult());
    }

    @Test
    void testProcessAsync_MultipleCalls() throws Exception {
        // Arrange
        DeferredResult<String> deferredResult1 = new DeferredResult<>();
        DeferredResult<String> deferredResult2 = new DeferredResult<>();

        // Act
        asyncService.processAsync(deferredResult1);
        asyncService.processAsync(deferredResult2);

        // Wait for processing
        Thread.sleep(200);

        // Assert
        assertTrue(deferredResult1.hasResult());
        assertTrue(deferredResult2.hasResult());
        assertEquals("Async processing finished", deferredResult1.getResult());
        assertEquals("Async processing finished", deferredResult2.getResult());
    }

    @Test
    void testProcessAsyncWithAnnotation_ConcurrentExecution() throws Exception {
        // Act
        CompletableFuture<String> result1 = asyncService.processAsyncWithAnnotation();
        CompletableFuture<String> result2 = asyncService.processAsyncWithAnnotation();

        // Wait for both to complete
        String response1 = result1.get(5, TimeUnit.SECONDS);
        String response2 = result2.get(5, TimeUnit.SECONDS);

        // Assert
        assertEquals("@Async processing finished", response1);
        assertEquals("@Async processing finished", response2);
        assertNotNull(response1);
        assertNotNull(response2);
    }

    @Test
    void testServiceConfiguration() {
        // Test that the service is properly configured
        assertNotNull(asyncService);
        assertNotNull(aggregationService);
    }

    // Helper method to create test FinalResponse
    private FinalResponse createTestFinalResponse() {
        FinalResponse response = new FinalResponse();
        
        User user = new User(1, "Test User", "testuser", "test@example.com", null, "123-456-7890", "test.com", null, null);
        response.setUser(user);
        
        HeaderResponse headerResponse = new HeaderResponse(java.util.Map.of(), java.util.Map.of(), "127.0.0.1", "http://test.com", null);
        response.setHeaderResponse(headerResponse);
        
        ExchangeRateResponse exchangeRateResponse = new ExchangeRateResponse("test", null, "terms", "USD", "2026-01-24", 1234567890, java.util.Map.of(), null);
        response.setExchangeRateResponse(exchangeRateResponse);
        
        return response;
    }
}
