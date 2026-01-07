package com.kalli.tek.async.service;


import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class ApiService {

    private final RestTemplate restTemplate = new RestTemplate();


    private final WebClient webClientCurrency;

    public ApiService(WebClient webClientCurrency) {
        this.webClientCurrency = webClientCurrency;
    }

    /*
        REFER THIS
        https://dev.to/devshefali/20-free-apis-you-should-know-as-a-developer-5a3o
     */

    @Async
    @Retry(name = "headerService")
    @CircuitBreaker(name = "headerService", fallbackMethod = "fallbackHeader")
    public CompletableFuture<String> callHeadersAPIApi() {
        if (log.isInfoEnabled()) {
            log.info("-------------->Calling headers API<------------");
        }
        String url = "https://httpbin.org/get"; // replace with real API
        String response = restTemplate.getForObject(url, String.class);
        return CompletableFuture.completedFuture("Weather: callHeadersAPI"+response );
    }



    @Async
    public CompletableFuture<String> callCurrencyApi() {
        String url = "https://api.exchangerate-api.com/v4/latest/USD";
        String response = restTemplate.getForObject(url, String.class);
        return CompletableFuture.completedFuture("News: callCurrency" +response);
    }


    private CompletableFuture<String> fallbackHeader(
            Throwable ex) {

        return CompletableFuture.completedFuture(
                "Header_SERVICE_UNAVAILABLE"
        );
    }



    @Async
    @Retry(name = "userService")
    @CircuitBreaker(name = "userService", fallbackMethod = "fallback")
    public CompletableFuture<String> callUsersApi() {
        log.info("-------------->Calling users API<------------");

        return webClientCurrency.get()
                .uri("/users2/2")
                .retrieve()
                .bodyToMono(String.class)
                .toFuture()
                .thenApply(resp -> "Currency: callUsersApi " + resp);
    }

    private CompletableFuture<String> fallback(Throwable ex) {
        log.warn("User API fallback triggered: {}", ex.toString());
        return CompletableFuture.completedFuture("USER_SERVICE_UNAVAILABLE");
    }


}

