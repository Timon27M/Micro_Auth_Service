package com.example.microService.config.keycloak;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class KeycloakWebClientConfig {

    private final KeycloakProperties properties;

    @Bean
    public WebClient keycloakWebClient() {
        return WebClient.builder().baseUrl(properties.baseUrl()).build();
    }
}
