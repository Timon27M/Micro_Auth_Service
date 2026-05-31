package com.example.microService.components;

import com.example.microService.config.keycloak.KeycloakProperties;
import com.example.microService.dto.keycloak.KeycloakTokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class KeycloakAdminClient {
    private final WebClient keycloakWebClient;
    private final KeycloakProperties properties;

    public Mono<KeycloakTokenResponse> getKeycloakProperties() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("grant_type", "password");
        form.add("client_id", properties.adminClientId());
        form.add("username", properties.adminUserName());
        form.add("password", properties.adminPassword());

        return keycloakWebClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", properties.adminRealm())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(form)
                .retrieve()
                .bodyToMono(KeycloakTokenResponse.class);
    }
}
