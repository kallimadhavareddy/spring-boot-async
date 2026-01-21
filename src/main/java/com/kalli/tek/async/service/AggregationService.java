package com.kalli.tek.async.service;

import com.kalli.tek.async.data.ExchangeRateResponse;
import com.kalli.tek.async.data.HeaderResponse;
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

    public CompletableFuture<String> aggregateResults() {
        log.info("Starting results aggregation with timeout: {}", aggregationTimeout);
        
        CompletableFuture<HeaderResponse> headersApiResult = apiService.callHeadersAPIApi();
        CompletableFuture<String> usersApiResult = apiService.callUsersApi();
        CompletableFuture<ExchangeRateResponse> currencyApiResult = apiService.callCurrencyApi();

        return CompletableFuture
                .allOf(headersApiResult, usersApiResult, currencyApiResult)
                .thenCompose(v -> {
                    log.info("All API calls completed, building response");
                    
                    // Handle individual results without blocking join()
                    CompletableFuture<String> headersResult = headersApiResult
                        .thenApply(headers -> formatHeaderResponse(headers))
                        .exceptionally(throwable -> {
                            log.warn("Headers API failed", throwable);
                            return includeFailedResponses ? 
                                "<b>Headers API: Failed - " + throwable.getMessage() + "</b>" : 
                                "<b>Headers API: Unavailable</b>";
                        });
                    
                    CompletableFuture<String> usersResult = usersApiResult
                        .thenApply(users -> formatUsersResponse(users))
                        .exceptionally(throwable -> {
                            log.warn("Users API failed", throwable);
                            return includeFailedResponses ? 
                                "<b>Users API: Failed - " + throwable.getMessage() + "</b>" : 
                                "<b>Users API: Unavailable</b>";
                        });
                    
                    CompletableFuture<String> currencyResult = currencyApiResult
                        .thenApply(currency -> formatCurrencyResponse(currency))
                        .exceptionally(throwable -> {
                            log.warn("Currency API failed", throwable);
                            return includeFailedResponses ? 
                                "<b>Currency API: Failed - " + throwable.getMessage() + "</b>" : 
                                "<b>Currency API: Unavailable</b>";
                        });
                    
                    // Combine all formatted results
                    return CompletableFuture.allOf(headersResult, usersResult, currencyResult)
                        .thenApply(result -> {
                            try {
                                String headersStr = headersResult.get(1, TimeUnit.SECONDS);
                                String usersStr = usersResult.get(1, TimeUnit.SECONDS);
                                String currencyStr = currencyResult.get(1, TimeUnit.SECONDS);
                                
                                return buildCombinedResponse(headersStr, usersStr, currencyStr);
                            } catch (Exception e) {
                                log.error("Error building combined response", e);
                                return "<b>Error building combined response: " + e.getMessage() + "</b>";
                            }
                        });
                })
                .orTimeout(aggregationTimeout.toMillis(), TimeUnit.MILLISECONDS)
                .exceptionally(throwable -> {
                    if (throwable instanceof TimeoutException) {
                        log.warn("Aggregation timed out after {}", aggregationTimeout);
                        return "<b>Aggregation timed out after " + aggregationTimeout + "</b>";
                    } else {
                        log.error("Aggregation failed", throwable);
                        return "<b>Aggregation failed: " + throwable.getMessage() + "</b>";
                    }
                });
    }
    
    String formatHeaderResponse(HeaderResponse headers) {
        if (headers == null) {
            return "<b>Headers API: No data available</b>";
        }
        return "<b>Headers API: " + headers.origin() + " (" + headers.url() + ")</b>";
    }
    
    String formatUsersResponse(String users) {
        if (users == null || users.trim().isEmpty()) {
            return "<b>Users API: No data available</b>";
        }
        return "<b>Users API: " + users + "</b>";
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
        CompletableFuture<String> usersApiResult = apiService.callUsersApi();
        CompletableFuture<ExchangeRateResponse> currencyApiResult = apiService.callCurrencyApi();

        return CompletableFuture
                .allOf(headersApiResult, usersApiResult, currencyApiResult)
                .thenApply(results -> {
                    log.info("All API calls completed for structured aggregation");
                    
                    HeaderResponse headers = headersApiResult.join();
                    String users = usersApiResult.join();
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
                        "AGGREGATION_FAILED",
                        null,
                        System.currentTimeMillis()
                    );
                });
    }
    
    // Record for structured response
    public record AggregationResult(
        HeaderResponse headers,
        String users,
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

