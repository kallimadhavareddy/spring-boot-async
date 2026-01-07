package com.kalli.tek.async.service;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;

import io.github.resilience4j.retry.Retry;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


import java.util.concurrent.CompletableFuture;

@Service
public class ApiService {

    private final WebClient webClientCurrency;
    private final Retry userRetry;
    private final CircuitBreaker userCB;



    public ApiService(WebClient webClientCurrency, Retry userRetry, CircuitBreaker userCB) {
        this.webClientCurrency = webClientCurrency;
        this.userRetry = userRetry;
        this.userCB = userCB;
    }

    @Async
    public CompletableFuture<String> callUsersApi() {
        System.out.println("Calling users API");
        return webClientCurrency.get()
                .uri("/users/tst¡/2")
                .retrieve()
                .bodyToMono(String.class)
                .transformDeferred(CircuitBreakerOperator.of(userCB))
                .transformDeferred(RetryOperator.of(userRetry))
                .doOnError(ex -> System.err.println("API FAILED: " + ex.getMessage()))
                .onErrorResume(ex -> Mono.just("USER_SERVICE_UNAVAILABLE"))
                .toFuture();
    }
}

