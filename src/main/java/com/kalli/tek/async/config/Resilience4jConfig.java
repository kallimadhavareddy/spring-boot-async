package com.kalli.tek.async.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;

import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.Retry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;


@Configuration
public class Resilience4jConfig {
    @Bean
    public Retry userRetry() {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofSeconds(1))
                .build();
        Retry retry = Retry.of("userRetry", config);
        retry.getEventPublisher()
                .onRetry(event ->
                        System.out.println("RETRY [" + event.getName() + "] attempt=" + event.getNumberOfRetryAttempts() + " lastException=" + event.getLastThrowable().getMessage())
                );

        return retry;
    }

    @Bean
    public CircuitBreaker userCB() {
        return CircuitBreaker.ofDefaults("userCB");
    }
}







