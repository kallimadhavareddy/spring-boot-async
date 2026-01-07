package com.kalli.tek.async.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

    @Slf4j
    @Component
    public class WebClientLoggingFilter implements ExchangeFilterFunction {

        @Override
        public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {

            // 🔹 Log request
            log.info("➡️  {} {}", request.method(), request.url());

            request.headers().forEach((key, values) ->
                    values.forEach(value ->
                            log.debug("REQUEST HEADER {}={}", key, mask(key, value))
                    )
            );

            return next.exchange(request)
                    .flatMap(response -> {
                        log.info("⬅️  STATUS {}", response.statusCode());
                        // Log body only for error responses
                        if (!response.statusCode().isError()) {
                            return response.bodyToMono(String.class)
                                    .defaultIfEmpty("")
                                    .flatMap(body -> {

                                        // ✅ PRINT RESPONSE
                                        log.info("⬅️  STATUS {}", response.statusCode());
                                        log.info("⬅️  BODY {}", body);

                                        // 🔄 Rebuild response so downstream can still read it
                                        ClientResponse newResponse = ClientResponse
                                                .create(response.statusCode())
                                                .headers(h -> h.addAll(response.headers().asHttpHeaders()))
                                                .body(body)
                                                .build();

                                        return Mono.just(newResponse);
                                    });
                        }

                        return response.bodyToMono(String.class)
                                .defaultIfEmpty("")
                                .flatMap(body -> {
                                    log.error("⬅️  ERROR BODY: {}", body);

                                    // Rebuild response
                                    return Mono.just(
                                            ClientResponse.create(response.statusCode())
                                                    .headers(h -> h.addAll(response.headers().asHttpHeaders()))
                                                    .body(body)
                                                    .build()
                                    );
                                });
                    });
        }

        private String mask(String key, String value) {
            return "Authorization".equalsIgnoreCase(key) ? "*****" : value;
        }
    }

