package com.kalli.tek.async.service;

import com.kalli.tek.async.data.ErrorResponse;
import com.kalli.tek.async.data.ExchangeRateResponse;
import com.kalli.tek.async.data.HeaderResponse;
import com.kalli.tek.async.exception.DownstreamHttpException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;

import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;


import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class ApiService {


    private final WebClient webClientHeader;
    private final WebClient webClientUser;
    private final WebClient webClientCurrency;
    private final Retry userRetry;
    private final CircuitBreaker userCB;



    public ApiService(WebClient webClientHeader, WebClient webClientUser, WebClient webClientCurrency, Retry userRetry, CircuitBreaker userCB) {
        this.webClientHeader = webClientHeader;
        this.webClientUser = webClientUser;
        this.webClientCurrency = webClientCurrency;
        this.userRetry = userRetry;
        this.userCB = userCB;
    }

    @Async
    public CompletableFuture<HeaderResponse> callHeadersAPIApi() {

        log.info("Calling Headers API");

        return webClientHeader.get()
                .uri("/get")
                .exchangeToMono(response -> getHeaderResponseMono(response,HeaderResponse.class))
                .transformDeferred(CircuitBreakerOperator.of(userCB))
                .transformDeferred(RetryOperator.of(userRetry))
                .onErrorResume(DownstreamHttpException.class, ex ->
                        Mono.just(new HeaderResponse(Map.of(),Map.of(),"Resume DoE","ResumeDoE",
                                new ErrorResponse(ex.statusCode(),ex.getMessage())
                        ))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(new HeaderResponse(Map.of(),Map.of(),"Exception","Exception",
                                new ErrorResponse(500, "Exception while calling api")
                        ))
                )
                .toFuture();
    }

   

    @Async
    public CompletableFuture<ExchangeRateResponse> callCurrencyApi() {
        return webClientCurrency.get()
                .uri("/USD")
                .exchangeToMono(response -> getResponseMono(response, ExchangeRateResponse.class))
                .transformDeferred(CircuitBreakerOperator.of(userCB))
                .transformDeferred(RetryOperator.of(userRetry))
                .onErrorResume(DownstreamHttpException.class, ex ->
                        Mono.just(new ExchangeRateResponse("","","","","",0l,Map.of(),
                                new ErrorResponse(ex.statusCode(),ex.getMessage())
                        ))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(new ExchangeRateResponse("","","","","",0l,Map.of(),
                                new ErrorResponse(500, "Exception while calling api")
                        ))
                )
                .toFuture();
    }

    @Async
    public CompletableFuture<String> callUsersApi() {
        System.out.println("Calling users API");
        return webClientUser.get()
                .uri("/users/tst¡/2")
                .retrieve()
                .bodyToMono(String.class)
                .transformDeferred(CircuitBreakerOperator.of(userCB))
                .transformDeferred(RetryOperator.of(userRetry))
                .doOnError(ex -> System.err.println("API FAILED: " + ex.getMessage()))
                .onErrorResume(ex -> Mono.just("USER_SERVICE_UNAVAILABLE"))
                .toFuture();
    }

    @NotNull
    
    private static Mono<HeaderResponse> getHeaderResponseMono(ClientResponse response, Class clazz) {
        if (response.statusCode().is2xxSuccessful()) {
            return response.bodyToMono(clazz);
        }

        // HTTP error handling
        return (Mono<HeaderResponse>) getObjectMono(response);
    }

    @NotNull

    private static Mono<ExchangeRateResponse> getResponseMono(ClientResponse response, Class clazz) {
        if (response.statusCode().is2xxSuccessful()) {
            return response.bodyToMono(clazz);
        }

        // HTTP error handling
        return (Mono<ExchangeRateResponse>) getObjectMono(response);
    }

    @NotNull
    private static Mono<?> getObjectMono(ClientResponse response) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("No response body")
                .flatMap(body -> {
                    log.error("Headers API HTTP {} - {}",
                            response.statusCode().value(), body);

                    return Mono.error(new DownstreamHttpException(
                            "Headers API failed",
                            response.statusCode().value(),
                            body
                    ));
                });
    }
}

