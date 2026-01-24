package com.kalli.tek.async.config;

import com.kalli.tek.async.filter.WebClientLoggingFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    private final WebClientLoggingFilter webClientLoggingFilter;

    public WebClientConfig(WebClientLoggingFilter webClientLoggingFilter) {
        this.webClientLoggingFilter = webClientLoggingFilter;
    }

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder()
                .filter(webClientLoggingFilter);
    }

    @Bean
    public WebClient webClientUser(WebClient.Builder builder) {
        return builder
                .baseUrl("https://jsonplaceholder.typicode.com")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
    
    @Bean
    public WebClient webClientHeader(WebClient.Builder builder) {
        return builder
                .baseUrl("https://httpbin.org")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
    
    @Bean
    public WebClient webClientCurrency(WebClient.Builder builder) {
        return builder
                .baseUrl("https://api.exchangerate-api.com/v4/latest/")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}

