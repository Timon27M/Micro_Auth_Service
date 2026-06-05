package com.example.microService.config.keycloak;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;

@Configuration
public class JwtConfig {

    @Value("${keycloak.base-url}")
    private String KEYCLOAK_BASE_URL;

    @Bean
    ReactiveJwtDecoder jwtDecoder() {

        return ReactiveJwtDecoders.fromIssuerLocation(
                KEYCLOAK_BASE_URL + "/realms/finflow"
        );
    }
}