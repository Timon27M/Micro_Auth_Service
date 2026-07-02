package com.example.microService.services;

import com.example.microService.components.KeycloakAdminClient;
import com.example.microService.components.KeycloakTokenClient;
import com.example.microService.config.keycloak.KeycloakProperties;
import com.example.microService.dto.auth.login.LoginRequest;
import com.example.microService.dto.auth.register.RegisterRequest;
import com.example.microService.dto.keycloak.KeycloakTokenResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeycloakService {

    private final WebClient keycloakWebClient;
    private final KeycloakProperties properties;
    private final KeycloakAdminClient keycloakAdminClient;
    private final KeycloakTokenClient keycloakTokenClient;

    public Mono<String> register(RegisterRequest request) {
        return keycloakAdminClient.getKeycloakProperties()
                .map(KeycloakTokenResponse::accessToken)
                .flatMap(token -> createUser(request, token));
    }

    public Mono<KeycloakTokenResponse> login(LoginRequest request) {
        return keycloakTokenClient.getToken(request.email(), request.password());
    }

    public Mono<Void> logout(String refreshToken) {
        return keycloakTokenClient.logout(refreshToken);
    }

    public Mono<Void> changePassword(String userId, String newPassword) {
        return keycloakAdminClient.getKeycloakProperties()
                .map(KeycloakTokenResponse::accessToken)
                .flatMap(token ->
                        resetPassword(userId, newPassword, token));
    }

    public Mono<String> createUser(RegisterRequest request, String token) {
        Map<String, Object> body = Map.of(
                "username", request.email(),
                "email", request.email(),
                "firstName", request.firstName(),
                "lastName", request.lastName(),
                "enabled", true,
                "emailVerified", true,
                "attributes", Map.of(
                        "phone", List.of(request.phone())
                ),
                "credentials", List.of(
                        Map.of(
                                "type", "password",
                                "value", request.password(),
                                "temporary", false
                        )
                )
        );

        return keycloakWebClient.post()
                .uri("/admin/realms/{realm}/users", properties.realm())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchangeToMono(response -> {
            if (response.statusCode().is2xxSuccessful()) {
                String location = response.headers()
                        .asHttpHeaders()
                        .getFirst(HttpHeaders.LOCATION);

                String userId = location.substring(location.lastIndexOf('/') + 1);

                return response.bodyToMono(Void.class)
                        .thenReturn(userId);
            } else {
                return response.createException()
                        .flatMap(Mono::error);
            }
        });
    }

    public Mono<KeycloakTokenResponse> updateTokens(@NonNull String refreshToken) {
        return keycloakTokenClient.refreshToken(refreshToken);
    }

    private Mono<Void> resetPassword(
            String userId,
            String password,
            String adminToken
    ) {

        Map<String, Object> body = Map.of(
                "type", "password",
                "value", password,
                "temporary", false
        );

        return keycloakWebClient.put()
                .uri(
                        "/admin/realms/{realm}/users/{userId}/reset-password",
                        properties.realm(),
                        userId
                )
                .header(
                        "Authorization",
                        "Bearer " + adminToken
                )
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Void.class);
    }
}