package com.example.microService.config.keycloak;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "keycloak")
public record KeycloakProperties( String baseUrl,
                                  String realm,
                                  String adminRealm,
                                  String adminClientId,
                                  String adminUserName,
                                  String adminPassword,
                                  String clientId,
                                  String clientSecret) {
}
