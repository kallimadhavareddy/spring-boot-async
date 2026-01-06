package com.kalli.tek.async.service;


import org.springframework.stereotype.Service;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.concurrent.Executor;

@Service
public class AsyncService {

    private final Executor executor;
    private final AggregationService aggregationService;

    public AsyncService(Executor executor, AggregationService aggregationService) {
        this.executor = executor;
        this.aggregationService = aggregationService;
    }

    public void processAsync(DeferredResult<String> deferredResult) {
        executor.execute(() -> {
            try {
                // Simulate long-running work
                Thread.sleep(3000);

                // Complete HTTP response
                deferredResult.setResult("Async processing finished");

            } catch (Exception e) {
                deferredResult.setErrorResult(e.getMessage());
            }
        });
    }
    public void aggregateResults(DeferredResult<String> deferredResult) {
        executor.execute(() -> {
            try {
                // Simulate long-running work
                Thread.sleep(3000);
                // Complete HTTP response
                deferredResult.setResult(aggregationService.aggregateResults().join());
            } catch (Exception e) {
                deferredResult.setErrorResult(e.getMessage());
            }
        });
    }
}

