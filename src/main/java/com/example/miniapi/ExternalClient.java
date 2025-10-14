package com.example.miniapi;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class ExternalClient {
    private final WebClient wc = WebClient.builder().build();

    public String fetchTitle(String url) {
        return wc.get().uri(url).retrieve().bodyToMono(String.class)
                .onErrorResume(ex -> Mono.just("fallback"))
                .block();
    }
}
