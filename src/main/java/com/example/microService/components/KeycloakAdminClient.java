package com.example.microService.components;

import com.example.microService.config.keycloak.KeycloakProperties;
import com.example.microService.dto.keycloak.KeycloakTokenResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeycloakAdminClient {
    private final WebClient keycloakWebClient;
    private final KeycloakProperties properties;

    @Value("${keycloak.admin-username}")
    private String adminUsername;

    @Value("${keycloak.admin-password}")
    private String adminPassword;

    public Mono<KeycloakTokenResponse> getKeycloakProperties() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("grant_type", "password");
        form.add("client_id", properties.adminClientId());
        form.add("username", adminUsername);
        form.add("password", adminPassword);

        log.info("Base url {}", properties.baseUrl());
        log.info("Realm {}", properties.adminRealm());
        log.info("Admin {}", adminUsername);
        log.info("Password {}", adminPassword);
//
//        log.info("Record={}", properties);
//
//        log.info("System ADMIN_PASSWORD={}", System.getenv("ADMIN_PASSWORD"));
//        log.info("System KEYCLOAK_ADMIN_PASSWORD={}", System.getenv("KEYCLOAK_ADMIN_PASSWORD"));
//
//        log.info("env={}", environment.getProperty("keycloak.admin-password"));
//        log.info("env2={}", environment.getProperty("ADMIN_PASSWORD"));

        return keycloakWebClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", properties.adminRealm())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(form)
                .retrieve()
                .bodyToMono(KeycloakTokenResponse.class);
    }
}
