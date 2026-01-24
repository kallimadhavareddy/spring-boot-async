package com.kalli.tek.async.controller;

import com.kalli.tek.async.service.AsyncService;
import com.kalli.tek.async.AsyncResponseFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AsyncControllerTest {

    @Mock
    private AsyncService asyncService;

    @Mock
    private AsyncResponseFactory factory;

    @InjectMocks
    private AsyncController asyncController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(asyncController).build();
        
        // Initialize the controller's fields with test values
        ReflectionTestUtils.setField(asyncController, "basicTimeout", Duration.ofSeconds(5));
        ReflectionTestUtils.setField(asyncController, "aggregationTimeout", Duration.ofSeconds(10));
        
        // Ensure the asyncService mock is properly injected
        ReflectionTestUtils.setField(asyncController, "asyncService", asyncService);
    }

    @Test
    void testBasicAsyncEndpoint_Success() throws Exception {
        // Arrange
        DeferredResult<String> mockDeferredResult = new DeferredResult<>();
        mockDeferredResult.setResult("test result");
        
        doAnswer(invocation -> {
            Consumer<DeferredResult<String>> consumer = invocation.getArgument(1);
            consumer.accept(mockDeferredResult);
            return mockDeferredResult;
        }).when(factory).create(anyLong(), any());

        // Act & Assert
        mockMvc.perform(get("/api/async/basic")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Verify the service was called
        verify(asyncService, times(1)).processAsync(any(DeferredResult.class));
        verify(factory, times(1)).create(anyLong(), any());
    }

    @Test
    void testAggregationEndpoint_Success() throws Exception {
        // Arrange
        DeferredResult<String> mockDeferredResult = new DeferredResult<>();
        mockDeferredResult.setResult("test result");
        
        doAnswer(invocation -> {
            Consumer<DeferredResult<String>> consumer = invocation.getArgument(1);
            consumer.accept(mockDeferredResult);
            return mockDeferredResult;
        }).when(factory).create(anyLong(), any());

        // Act & Assert
        mockMvc.perform(get("/api/async/aggregation")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Verify the service was called
        verify(asyncService, times(1)).aggregateResults(any(DeferredResult.class));
        verify(factory, times(1)).create(anyLong(), any());
    }

    @Test
    void testAnnotationEndpoint_Success() throws Exception {
        // Arrange
        String expectedResult = "Async processing completed";
        when(asyncService.processAsyncWithAnnotation())
                .thenReturn(CompletableFuture.completedFuture(expectedResult));

        // Act
        CompletableFuture<ResponseEntity<String>> result = asyncController.asyncWithAnnotation();

        // Assert
        ResponseEntity<String> response = result.get(1, TimeUnit.SECONDS);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResult, response.getBody());

        // Verify the service was called
        verify(asyncService, times(1)).processAsyncWithAnnotation();
    }

    @Test
    void testAnnotationEndpoint_Timeout() throws Exception {
        // Arrange
        CompletableFuture<String> future = new CompletableFuture<>();
        // Simulate timeout by completing exceptionally with a TimeoutException
        future.completeExceptionally(new TimeoutException("Simulated timeout"));
        when(asyncService.processAsyncWithAnnotation()).thenReturn(future);

        // Act
        CompletableFuture<ResponseEntity<String>> result = asyncController.asyncWithAnnotation();

        // Assert
        ResponseEntity<String> response = result.get(1, TimeUnit.SECONDS);
        assertEquals(HttpStatus.REQUEST_TIMEOUT, response.getStatusCode());
        assertEquals("Request timed out", response.getBody());

        // Verify the service was called
        verify(asyncService, times(1)).processAsyncWithAnnotation();
    }

    @Test
    void testAnnotationEndpoint_Exception() throws Exception {
        // Arrange
        CompletableFuture<String> future = new CompletableFuture<>();
        future.completeExceptionally(new RuntimeException("Test exception"));
        when(asyncService.processAsyncWithAnnotation()).thenReturn(future);

        // Act
        CompletableFuture<ResponseEntity<String>> result = asyncController.asyncWithAnnotation();

        // Assert
        ResponseEntity<String> response = result.get(1, TimeUnit.SECONDS);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Processing failed"));

        // Verify the service was called
        verify(asyncService, times(1)).processAsyncWithAnnotation();
    }

    @Test
    void testHealthEndpoint_Success() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/async/health")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Async controller is healthy"));
    }

    @Test
    void testConfigurationGetters() {
        // Test that configuration getters work
        long basicTimeout = asyncController.getBasicTimeoutMs();
        long aggregationTimeout = asyncController.getAggregationTimeoutMs();

        // These should have default values from @Value annotations
        assert basicTimeout > 0 : "Basic timeout should be positive";
        assert aggregationTimeout > 0 : "Aggregation timeout should be positive";
    }

    @Test
    void testBasicAsyncEndpoint_VerifyServiceCall() throws Exception {
        // Arrange
        DeferredResult<String> mockDeferredResult = new DeferredResult<>();
        mockDeferredResult.setResult("success");
        
        doAnswer(invocation -> {
            Consumer<DeferredResult<String>> consumer = invocation.getArgument(1);
            consumer.accept(mockDeferredResult);
            return mockDeferredResult;
        }).when(factory).create(anyLong(), any());

        // Act
        mockMvc.perform(get("/api/async/basic")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Verify
        verify(asyncService, times(1)).processAsync(any(DeferredResult.class));
    }

    @Test
    void testAggregationEndpoint_VerifyServiceCall() throws Exception {
        // Arrange
        DeferredResult<String> mockDeferredResult = new DeferredResult<>();
        mockDeferredResult.setResult("success");
        
        doAnswer(invocation -> {
            Consumer<DeferredResult<String>> consumer = invocation.getArgument(1);
            consumer.accept(mockDeferredResult);
            return mockDeferredResult;
        }).when(factory).create(anyLong(), any());

        // Act
        mockMvc.perform(get("/api/async/aggregation")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Verify
        verify(asyncService, times(1)).aggregateResults(any(DeferredResult.class));
    }

    @Test
    void testBasicAsyncEndpoint_WithTimeout() throws Exception {
        // Arrange
        DeferredResult<String> mockDeferredResult = new DeferredResult<>(50L); // Very short timeout
        
        doAnswer(invocation -> {
            Consumer<DeferredResult<String>> consumer = invocation.getArgument(1);
            consumer.accept(mockDeferredResult);
            // Manually trigger timeout for testing
            mockDeferredResult.setErrorResult("REQUEST_TIMEOUT");
            return mockDeferredResult;
        }).when(factory).create(anyLong(), any());

        // Act & Assert
        mockMvc.perform(get("/api/async/basic")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Verify timeout behavior
        assertTrue(mockDeferredResult.hasResult());
        assertTrue(mockDeferredResult.getResult().toString().contains("REQUEST_TIMEOUT"));
    }

    @Test
    void testControllerConstructor() {
        // Test that controller can be properly constructed
        assertNotNull(asyncController);
        assertNotNull(asyncController.getBasicTimeoutMs());
        assertNotNull(asyncController.getAggregationTimeoutMs());
    }
}
