package com.kalli.tek.async.service;


import com.kalli.tek.async.data.ExchangeRateResponse;
import com.kalli.tek.async.data.HeaderResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service

@Slf4j
public class AggregationService {

    private final ApiService apiService;

    public AggregationService(ApiService apiService) {
        this.apiService = apiService;
    }

    public CompletableFuture<String> aggregateResults() {

        CompletableFuture<HeaderResponse> headersApiResult = apiService.callHeadersAPIApi();
        CompletableFuture<String> usersApiResult = apiService.callUsersApi();
        CompletableFuture<ExchangeRateResponse> currencyApiResult = apiService.callCurrencyApi();

        return CompletableFuture
                .allOf(headersApiResult, usersApiResult, currencyApiResult)
                .thenApply(v -> """
                        Combined Response:<br>
                        <b>%s </b> <br>
                        <b>%s </b> <br>
                        <b>%s </b> <br>
                        """.formatted(
                        headersApiResult.join(),
                        usersApiResult.join(),
                        currencyApiResult.join()
                ));
    }
}

