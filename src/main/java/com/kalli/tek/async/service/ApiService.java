package com.kalli.tek.async.service;

import com.kalli.tek.async.data.ErrorResponse;
import com.kalli.tek.async.data.ExchangeRateResponse;
import com.kalli.tek.async.data.HeaderResponse;
import com.kalli.tek.async.data.User;
import com.kalli.tek.async.exception.DownstreamHttpException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;

import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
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

        log.info("Calling Headers API test");

        return webClientHeader.get()
                .uri("/get")
                .exchangeToMono(response ->
                        handleResponse(response, HeaderResponse.class, "Headers")
                )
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
                .exchangeToMono(response ->
                        handleResponse(response, ExchangeRateResponse.class, "ExchangeRate")
                )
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
    public CompletableFuture<User> callUsersApi() {
        log.info("Calling users API");
        return webClientUser.get()
                .uri("/users/2")
                .retrieve()
                .bodyToMono(User.class)
                .transformDeferred(CircuitBreakerOperator.of(userCB))
                .transformDeferred(RetryOperator.of(userRetry))
                .doOnError(ex -> System.err.println("API FAILED: " + ex.getMessage()))
                .onErrorResume(DownstreamHttpException.class, ex ->
                        Mono.just(new User(
                                0,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                new ErrorResponse(ex.statusCode(),ex.getMessage())
                        )))
                .onErrorResume(Exception.class, ex ->
                        Mono.just(new User(
                                0,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                new ErrorResponse(500, "Exception while calling api")
                        ))
                )
                .toFuture();
    }

    private static <T> Mono<T> handleResponse(
            ClientResponse response,
            Class<T> bodyClass,
            String apiName
    ) {
        if (response.statusCode().is2xxSuccessful()) {
            return response.bodyToMono(bodyClass);
        }

        return response.bodyToMono(String.class)
                .defaultIfEmpty("No response body")
                .flatMap(body -> {
                    log.error("{} API HTTP {} - {}",
                            apiName,
                            response.statusCode().value(),
                            body);

                    return Mono.error(new DownstreamHttpException(
                            apiName + " API failed",
                            response.statusCode().value(),
                            body
                    ));
                });
    }

}

