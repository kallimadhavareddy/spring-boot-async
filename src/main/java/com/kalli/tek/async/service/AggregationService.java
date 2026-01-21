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
    
    String formatHeaderResponse(HeaderResponse headers) {
        if (headers == null) {
            return "<b>Headers API: No data available</b>";
        }
        return "<b>Headers API: " + headers.origin() + " (" + headers.url() + ")</b>";
    }
    

    
    String formatCurrencyResponse(ExchangeRateResponse currency) {
        if (currency == null) {
            return "<b>Currency API: No data available</b>";
        }
        return "<b>Currency API: " + currency.base() + " -> " + currency.rates().size() + " rates</b>";
    }
    
    String buildCombinedResponse(String headers, String users, String currency) {
        return """
                Combined Response:<br>
                %s<br>
                %s<br>
                %s<br>
                """.formatted(headers, users, currency);
    }
    
    // Alternative method that returns structured data instead of HTML
    public CompletableFuture<AggregationResult> aggregateResultsStructured() {
        log.info("Starting structured results aggregation with timeout: {}", aggregationTimeout);
        
        CompletableFuture<HeaderResponse> headersApiResult = apiService.callHeadersAPIApi();
        CompletableFuture<User> usersApiResult = apiService.callUsersApi();
        CompletableFuture<ExchangeRateResponse> currencyApiResult = apiService.callCurrencyApi();

        return CompletableFuture
                .allOf(headersApiResult, usersApiResult, currencyApiResult)
                .thenApply(results -> {
                    log.info("All API calls completed for structured aggregation");
                    
                    HeaderResponse headers = headersApiResult.join();
                    User users = usersApiResult.join();
                    ExchangeRateResponse currency = currencyApiResult.join();
                    
                    return new AggregationResult(
                        headers,
                        users,
                        currency,
                        System.currentTimeMillis()
                    );
                })
                .orTimeout(aggregationTimeout.toMillis(), TimeUnit.MILLISECONDS)
                .exceptionally(throwable -> {
                    log.error("Structured aggregation failed", throwable);
                    return new AggregationResult(
                        null,
                        null,
                        null,
                        System.currentTimeMillis()
                    );
                });
    }
    
    // Record for structured response
    public record AggregationResult(
        HeaderResponse headers,
        User users,
        ExchangeRateResponse currency,
        long timestamp
    ) {}
    
    // Getter methods for configuration
    public Duration getAggregationTimeout() {
        return aggregationTimeout;
    }
    
    public boolean isIncludeFailedResponses() {
        return includeFailedResponses;
    }
}

