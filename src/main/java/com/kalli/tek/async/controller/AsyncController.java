package com.kalli.tek.async.controller;


import com.kalli.tek.async.AsyncResponseFactory;
import com.kalli.tek.async.service.AsyncService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

@RestController
public class AsyncController {

    private final AsyncService asyncService;
    private final AsyncResponseFactory factory;


    public AsyncController(AsyncService asyncService, AsyncResponseFactory factory) {
        this.asyncService = asyncService;
        this.factory = factory;
    }

    @GetMapping("/async")
    public DeferredResult<String> async() {
        DeferredResult<String> deferred = new DeferredResult<>(5_000L);
        deferred.onTimeout(() -> deferred.setResult("TIMEOUT"));
        deferred.onError(ex -> deferred.setErrorResult(ex.getMessage()));
        asyncService.processAsync(deferred);
        return deferred;
    }

    @GetMapping("/async/two")
    public DeferredResult<String> asyncTwo() {
        return factory.create(10_000, asyncService::aggregateResults);
    }
}




