package com.example.microService.services;

import com.example.microService.components.KeycloakTokenClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class KeycloakService {

    private final WebClient webClient;
    private final KeycloakTokenClient keycloakTokenClient;

    public Mono<String> getToken(String email, String password) {
        return keycloakTokenClient.getToken(email, password)
                .map(token -> token.accessToken());
    }
}