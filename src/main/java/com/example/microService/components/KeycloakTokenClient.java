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
public class KeycloakTokenClient {

    private final WebClient keycloakWebClient;
    private final KeycloakProperties properties;

    public Mono<KeycloakTokenResponse> getToken(
            String username,
            String password
    ) {

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("grant_type", "password");
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        form.add("username", username);
        form.add("password", password);

        return keycloakWebClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token",
                        properties.realm())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(form)
                .retrieve()
                .bodyToMono(KeycloakTokenResponse.class);
    }

    public Mono<KeycloakTokenResponse> refreshToken(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("grant_type", "refresh_token");
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        form.add("refresh_token", refreshToken);

        return keycloakWebClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", properties.realm())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(form)
                .retrieve()
                .bodyToMono(KeycloakTokenResponse.class);
    }

    public Mono<Void> logout(String refreshToken) {
        MultiValueMap<String, String> form =
                new LinkedMultiValueMap<>();

        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        form.add("refresh_token", refreshToken);

        return keycloakWebClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/logout",
                        properties.realm())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(form)
                .retrieve()
                .bodyToMono(Void.class);
    }
}