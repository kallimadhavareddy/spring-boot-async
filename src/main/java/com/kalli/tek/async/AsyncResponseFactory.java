package com.kalli.tek.async;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.util.function.Consumer;

@Slf4j
@Component
public class AsyncResponseFactory {
    
    @Value("${async-factory.default-timeout:10s}")
    private Duration defaultTimeout;
    
    @Value("${async-factory.include-error-details:true}")
    private boolean includeErrorDetails;

    public <T> DeferredResult<T> create(long timeoutMs, Consumer<DeferredResult<T>> executor) {
        log.debug("Creating DeferredResult with timeout: {}ms", timeoutMs);
        
        DeferredResult<T> deferred = new DeferredResult<>(timeoutMs);

        deferred.onTimeout(() -> {
            String message = "Request timed out after " + timeoutMs + "ms";
            log.warn(message);
            deferred.setErrorResult(includeErrorDetails ? message : "REQUEST_TIMEOUT");
        });

        deferred.onError(throwable -> {
            String message = "Request failed: " + (throwable != null ? throwable.getMessage() : "Unknown error");
            log.error(message, throwable);
            deferred.setErrorResult(includeErrorDetails ? message : "PROCESSING_ERROR");
        });
        
        try {
            executor.accept(deferred);
            log.debug("DeferredResult executor completed successfully");
        } catch (Exception e) {
            log.error("Error executing DeferredResult executor", e);
            deferred.setErrorResult("SETUP_ERROR: " + e.getMessage());
        }

        return deferred;
    }
    
    public <T> DeferredResult<T> create(Consumer<DeferredResult<T>> executor) {
        return create(defaultTimeout.toMillis(), executor);
    }
    
    public <T> DeferredResult<T> createWithDefaultTimeout(Consumer<DeferredResult<T>> executor) {
        log.debug("Creating DeferredResult with default timeout: {}ms", defaultTimeout.toMillis());
        return create(defaultTimeout.toMillis(), executor);
    }
    
    // Getter methods for configuration
    public long getDefaultTimeoutMs() {
        return defaultTimeout.toMillis();
    }
    
    public boolean isIncludeErrorDetails() {
        return includeErrorDetails;
    }
}

