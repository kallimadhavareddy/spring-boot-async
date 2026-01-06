package com.kalli.tek.async;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.function.Consumer;

@Component
public class AsyncResponseFactory {

    public <T> DeferredResult<T> create(long timeoutMs,Consumer<DeferredResult<T>> executor) {

        DeferredResult<T> deferred = new DeferredResult<>(timeoutMs);

        deferred.onTimeout(() -> deferred.setErrorResult("TIMEOUT"));

        deferred.onError(ex -> deferred.setErrorResult(ex.getMessage()));

        executor.accept(deferred);

        return deferred;
    }
}

