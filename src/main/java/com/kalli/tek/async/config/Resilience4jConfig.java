package com.kalli.tek.async.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@Slf4j
public class Resilience4jConfig {
    
    @Value("${resilience4j.retry.max-attempts:3}")
    private int maxRetryAttempts;
    
    @Value("${resilience4j.retry.wait-duration:1s}")
    private Duration retryWaitDuration;
    
    @Value("${resilience4j.circuitbreaker.failure-rate-threshold:50}")
    private float failureRateThreshold;
    
    @Value("${resilience4j.circuitbreaker.wait-duration-in-open-state:30s}")
    private Duration waitDurationInOpenState;
    
    @Value("${resilience4j.circuitbreaker.sliding-window-size:10}")
    private int slidingWindowSize;
    @Bean
    public Retry userRetry() {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(maxRetryAttempts)
                .waitDuration(retryWaitDuration)
               /* .retryExceptions(
                    java.net.ConnectException.class,
                    java.net.SocketTimeoutException.class,
                    java.util.concurrent.TimeoutException.class,
                    org.springframework.web.reactive.function.client.WebClientRequestException.class
                )
                .ignoreExceptions(
                    IllegalArgumentException.class,
                    java.nio.file.AccessDeniedException.class
                )*/
                .build();
        
        Retry retry = Retry.of("userRetry", config);
        
        // Enhanced event publishing for monitoring
        retry.getEventPublisher()
                .onRetry(event -> {
                    log.warn("RETRY [{}] attempt={} - Exception: {}", 
                            event.getName(), 
                            event.getNumberOfRetryAttempts(), 
                            event.getLastThrowable() != null ? event.getLastThrowable().getMessage() : "Unknown");
                })
                .onSuccess(event -> {
                    if (event.getNumberOfRetryAttempts() > 1) {
                        log.info("RETRY [{}] succeeded after {} attempts", 
                                event.getName(), 
                                event.getNumberOfRetryAttempts());
                    }
                })
                .onError(event -> {
                    log.error("RETRY [{}] failed after {} attempts - Final exception: {}", 
                            event.getName(), 
                            event.getNumberOfRetryAttempts(),
                            event.getLastThrowable() != null ? event.getLastThrowable().getMessage() : "Unknown");
                });

        return retry;
    }

    @Bean
    public CircuitBreaker userCB() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(failureRateThreshold)
                .waitDurationInOpenState(waitDurationInOpenState)
                .slidingWindowSize(slidingWindowSize)
                .minimumNumberOfCalls(5)
                .permittedNumberOfCallsInHalfOpenState(3)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                /*.recordExceptions(
                    java.net.ConnectException.class,
                    java.net.SocketTimeoutException.class,
                    java.util.concurrent.TimeoutException.class,
                    org.springframework.web.reactive.function.client.WebClientRequestException.class,
                    com.kalli.tek.async.exception.DownstreamHttpException.class
                )
                .ignoreExceptions(
                    IllegalArgumentException.class,
                    java.nio.file.AccessDeniedException.class
                )*/
                .build();
        
        CircuitBreaker circuitBreaker = CircuitBreaker.of("userCB", config);
        
        // Enhanced circuit breaker event publishing
        circuitBreaker.getEventPublisher()
                .onStateTransition(event -> {
                    log.info("CIRCUIT BREAKER [{}] {} -> {}", 
                            event.getCircuitBreakerName(),
                            event.getStateTransition().getFromState(),
                            event.getStateTransition().getToState());
                })
                .onFailureRateExceeded(event -> {
                    log.warn("CIRCUIT BREAKER [{}] failure rate exceeded: {}%", 
                            event.getCircuitBreakerName(),
                            event.getFailureRate());
                })
                .onCallNotPermitted(event -> {
                    log.warn("CIRCUIT BREAKER [{}] call not permitted - Circuit is OPEN", 
                            event.getCircuitBreakerName());
                })
                .onError(event -> {
                    log.error("CIRCUIT BREAKER [{}] recorded error: {}", 
                            event.getCircuitBreakerName(),
                            event.getThrowable().getMessage());
                })
                .onSuccess(event -> {
                    log.debug("CIRCUIT BREAKER [{}] recorded success", 
                             event.getCircuitBreakerName());
                });
        
        return circuitBreaker;
    }
    
    // Additional beans for different services if needed
    @Bean
    public CircuitBreaker currencyApiCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(40.0f)  // Lower threshold for critical currency API
                .waitDurationInOpenState(Duration.ofSeconds(60))  // Longer wait time
                .slidingWindowSize(20)
                .minimumNumberOfCalls(10)
                .permittedNumberOfCallsInHalfOpenState(5)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .build();
        
        return CircuitBreaker.of("currencyApiCB", config);
    }
    
    @Bean
    public Retry currencyApiRetry() {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(5)  // More retries for critical currency API
                .waitDuration(Duration.ofSeconds(2))
                .build();
        
        return Retry.of("currencyApiRetry", config);
    }
}







