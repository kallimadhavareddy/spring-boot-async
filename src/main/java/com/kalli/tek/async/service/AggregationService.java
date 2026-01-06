package com.kalli.tek.async.service;


import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class AggregationService {

    private final ApiService apiService;

    public AggregationService(ApiService apiService) {
        this.apiService = apiService;
    }

    public CompletableFuture<String> aggregateResults() {

        CompletableFuture<String> weather = apiService.callWeatherApi();
        CompletableFuture<String> news = apiService.callNewsApi();
        CompletableFuture<String> currency = apiService.callCurrencyApi();

        return CompletableFuture
                .allOf(weather, news, currency)
                .thenApply(v -> """
                        Combined Response:<br>
                        <b>%s </b> <br>
                        <b>%s </b> <br>
                        <b>%s </b> <br>
                        """.formatted(
                        weather.join(),
                        news.join(),
                        currency.join()
                ));
    }
}

