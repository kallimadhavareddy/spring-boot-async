package com.kalli.tek.async.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.CompletableFuture;

@Service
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
    public CompletableFuture<String> callWeatherApi() {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=52.52&longitude=13.41&current=temperature_2m,wind_speed_10m&hourly=temperature_2m,relative_humidity_2m,wind_speed_10m"; // replace with real API
        String response = restTemplate.getForObject(url, String.class);
        return CompletableFuture.completedFuture("Weather: callWeatherAPI"+response );
    }

    @Async
    public CompletableFuture<String> callNewsApi() {
        String url = "https://newsapi.org/v2/everything?q=tesla&from=2025-11-28&sortBy=publishedAt&apiKey=1709c2d7657a44df97fa291efc045e2e";
        String response = restTemplate.getForObject(url, String.class);
        return CompletableFuture.completedFuture("News: callNewsApi" +response);
    }

    @Async
    public CompletableFuture<String> callCurrencyApi() {
//        String url = "https://api.frankfurter.dev/v1/latest"; // replace with real API
//        String response = restTemplate.getForObject(url, String.class);
        return CompletableFuture.completedFuture("Currency: callCurrencyApi"+getData() );
    }

    public String getData() {
        return webClientCurrency.get()
                .uri("/data")
                .retrieve().bodyToMono(String.class)
                .block();
    }

}

