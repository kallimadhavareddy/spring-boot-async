package com.kalli.tek.async.service;

import com.kalli.tek.async.data.ExchangeRateResponse;
import com.kalli.tek.async.data.FinalResponse;
import com.kalli.tek.async.data.HeaderResponse;
import com.kalli.tek.async.data.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@Slf4j
public class AggregationService {

    private final ApiService apiService;
    
    @Value("${aggregation.timeout:15s}")
    private Duration aggregationTimeout;
    
    @Value("${aggregation.include-failed-responses:true}")
    private boolean includeFailedResponses;

    public AggregationService(ApiService apiService) {
        this.apiService = apiService;
    }

    public CompletableFuture<FinalResponse> aggregateResults() {
        log.info("Starting results aggregation with timeout: {}", aggregationTimeout);
        
        CompletableFuture<HeaderResponse> headersApiResult = apiService.callHeadersAPIApi();
        CompletableFuture<User> usersApiResult = apiService.callUsersApi();
        CompletableFuture<ExchangeRateResponse> currencyApiResult = apiService.callCurrencyApi();

        return CompletableFuture
                .allOf(headersApiResult, usersApiResult, currencyApiResult)
                .thenCompose(v -> {
                    FinalResponse finalResponse = new FinalResponse();
                    finalResponse.setHeaderResponse(headersApiResult.join());
                    finalResponse.setUser(usersApiResult.join());
                    finalResponse.setExchangeRateResponse(currencyApiResult.join());
                    return CompletableFuture.completedFuture(finalResponse);
                });

    }
}

