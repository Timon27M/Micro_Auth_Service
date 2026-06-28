package com.example.microService.security;

import com.example.microService.components.CookieServerBearerTokenConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain filterChain(
            ServerHttpSecurity http,
            CookieServerBearerTokenConverter cookieServerBearerTokenConverter, CustomAuthenticationEntryPoint customAuthenticationEntryPoint) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange ->
                        exchange.pathMatchers(
                                        "/auth/login",
                                        "/auth/register",
                                        "/auth/refresh",
                                        "/v3/api-docs/**",
                                        "/swagger-ui/**",
                                        "/swagger-ui.html",
                                        "/webjars/**"
                                ).permitAll()
                                .anyExchange().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                )
                .oauth2ResourceServer(
                        oauth2 -> oauth2.bearerTokenConverter(cookieServerBearerTokenConverter).jwt(Customizer.withDefaults())
                )
                .build();
    }
}