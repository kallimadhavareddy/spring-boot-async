package com.kalli.tek.async.service;

import com.kalli.tek.async.data.FinalResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
public class AsyncService {

    private final Executor executor;
    private final AggregationService aggregationService;
    
    @Value("${async.processing.delay:3s}")
    private Duration processingDelay;
    
    @Value("${async.processing.timeout:10s}")
    private Duration processingTimeout;

    public AsyncService(@Qualifier("asyncExecutor") Executor executor, AggregationService aggregationService) {
        this.executor = executor;
        this.aggregationService = aggregationService;
    }

    public void processAsync(DeferredResult<String> deferredResult) {
        log.info("Starting async processing with delay: {}", processingDelay);
        
        CompletableFuture
            .supplyAsync(() -> {
                try {
                    Thread.sleep(processingDelay.toMillis());
                    log.info("Async processing completed successfully");
                    return "Async processing finished";
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Processing interrupted", e);
                }
            }, executor)
            .orTimeout(processingTimeout.toMillis(), TimeUnit.MILLISECONDS)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    if (throwable instanceof TimeoutException) {
                        log.warn("Async processing timed out after {}", processingTimeout);
                        deferredResult.setErrorResult("Processing timed out");
                    } else {
                        log.error("Error during async processing", throwable);
                        deferredResult.setErrorResult("Processing failed: " + throwable.getMessage());
                    }
                } else {
                    log.info("Async processing completed successfully");
                    deferredResult.setResult(result);
                }
            });
    }
    public void aggregateResults(DeferredResult<FinalResponse> deferredResult) {
        log.info("Starting results aggregation with timeout: {}", processingTimeout);
        
        executor.execute(() -> {
            try {
                // Non-blocking aggregation with timeout
                aggregationService.aggregateResults()
                    .orTimeout(processingTimeout.toMillis(), TimeUnit.MILLISECONDS)
                    .whenComplete((result, throwable) -> {
                        if (throwable != null) {
                            if (throwable instanceof TimeoutException) {
                                log.warn("Aggregation timed out after {}", processingTimeout);
                                deferredResult.setErrorResult("Aggregation timed out");
                            } else {
                                log.error("Error during aggregation", throwable);
                                deferredResult.setErrorResult("Aggregation failed: " + throwable.getMessage());
                            }
                        } else {
                            log.info("Aggregation completed successfully");
                            deferredResult.setResult(result);
                        }
                    });
                    
            } catch (Exception e) {
                log.error("Unexpected error during aggregation setup", e);
                deferredResult.setErrorResult("Setup failed: " + e.getMessage());
            }
        });
    }
    
    // Alternative method using @Async annotation
    @Async
    public CompletableFuture<String> processAsyncWithAnnotation() {
        log.info("Starting @Async processing with delay: {}", processingDelay);
        
        return CompletableFuture
            .supplyAsync(() -> {
                try {
                    Thread.sleep(processingDelay.toMillis());
                    log.info("@Async processing completed");
                    return "@Async processing finished";
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("@Async processing interrupted", e);
                }
            })
            .thenApply(result -> {
                log.info("@Async processing finished successfully");
                return result;
            })
            .exceptionally(throwable -> {
                log.error("Error in @Async processing", throwable);
                throw new RuntimeException("@Async processing failed", throwable);
            });
    }
    
    // Getter methods for configuration
    public Duration getProcessingDelay() {
        return processingDelay;
    }
    
    public Duration getProcessingTimeout() {
        return processingTimeout;
    }
}

