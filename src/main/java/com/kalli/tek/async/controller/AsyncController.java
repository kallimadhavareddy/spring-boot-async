package com.kalli.tek.async.controller;

import com.kalli.tek.async.AsyncResponseFactory;
import com.kalli.tek.async.data.FinalResponse;
import com.kalli.tek.async.service.AsyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@RestController
@RequestMapping("/api/async")
@CrossOrigin(origins = "http://localhost:4200") // instead of nginx we used this CrossOrigin to enable trafic between Angular and spring boot
public class AsyncController {

    private final AsyncService asyncService;
    private final AsyncResponseFactory factory;
    
    @Value("${controller.timeout.basic:5s}")
    private Duration basicTimeout;
    
    @Value("${controller.timeout.aggregation:10s}")
    private Duration aggregationTimeout;

    public AsyncController(AsyncService asyncService, AsyncResponseFactory factory) {
        this.asyncService = asyncService;
        this.factory = factory;
    }

    @GetMapping("/basic")
    public DeferredResult<String> async() {
        log.info("Received request for basic async processing");
        
        return factory.create(basicTimeout.toMillis(), deferredResult -> {
            log.info("Starting basic async processing with timeout: {}ms", basicTimeout.toMillis());
            asyncService.processAsync(deferredResult);
        });
    }

    @GetMapping("/aggregation")
    public DeferredResult<FinalResponse> asyncTwo() {
        log.info("Received request for async aggregation");
        
        return factory.create(aggregationTimeout.toMillis(), deferredResult -> {
            log.info("Starting async aggregation with timeout: {}ms", aggregationTimeout.toMillis());
            asyncService.aggregateResults(deferredResult);
        });
    }
    
    @GetMapping("/annotation")
    public CompletableFuture<ResponseEntity<String>> asyncWithAnnotation() {
        log.info("Received request for @Async processing");
        
        return asyncService.processAsyncWithAnnotation()
            .orTimeout(basicTimeout.toMillis(), TimeUnit.MILLISECONDS)
            .thenApply(result -> {
                log.info("@Async processing completed successfully");
                return ResponseEntity.ok(result);
            })
            .exceptionally(throwable -> {
                Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
                if (cause instanceof TimeoutException) {
                    log.warn("@Async processing timed out after {}ms", basicTimeout.toMillis());
                    return ResponseEntity.status(408).body("Request timed out");
                } else {
                    log.error("@Async processing failed", throwable);
                    return ResponseEntity.status(500).body("Processing failed: " + throwable.getMessage());
                }
            });
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.debug("Health check requested");
        return ResponseEntity.ok("Async controller is healthy");
    }

    // Getter methods for configuration
    public long getBasicTimeoutMs() {
        return basicTimeout.toMillis();
    }
    public long getAggregationTimeoutMs() {
        return aggregationTimeout.toMillis();
    }
}




