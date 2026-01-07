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
        CompletableFuture<String> news = apiService.callUsersApi();
              return CompletableFuture
                .allOf( news)
                .thenApply(v -> """
                        Combined Response:<br>
                        <b>%s </b> <br>
                    
                        """.formatted(

                        news.join()

                ));
    }
}

