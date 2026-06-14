package com.example.microService.services;

import com.example.microService.dto.auth.changePassword.ChangePasswordRequest;
import com.example.microService.dto.auth.login.LoginRequest;
import com.example.microService.dto.auth.register.RegisterRequest;
//import com.example.microService.events.UserCreatedEvent;
import com.example.microService.dto.keycloak.KeycloakTokenResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finflow.events.user.UserCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final KeycloakService keycloakService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final UserCredentialService phoneService;

    public Mono<Void> register(RegisterRequest request) {
        return phoneService.savePhone(request.phone(), request.email())
                .then(Mono.defer(() -> keycloakService.register(request)))
                .flatMap(userId -> {
                    UserCreatedEvent event = new UserCreatedEvent(
                            UUID.fromString(userId),
                            request.email(),
                            request.firstName(),
                            request.lastName(),
                            request.phone()
                    );

//                    ObjectMapper mapper = new ObjectMapper();
//
//                    try {
//                        System.out.println(
//                                mapper.writeValueAsString(event)
//                        );
//                    } catch (JsonProcessingException e) {
//                        throw new RuntimeException(e);
//                    }

                    return Mono.fromFuture(
                            kafkaTemplate.send("user-created", event)
                    ).then();
                });
    }

    public Mono<KeycloakTokenResponse> login(ServerWebExchange exchange, LoginRequest request) {
        HttpCookie refreshCookie1 =
                exchange.getRequest()
                        .getCookies()
                        .getFirst("refresh_token");

        HttpCookie accessCookie1 =
                exchange.getRequest()
                        .getCookies()
                        .getFirst("access_token");

        if (refreshCookie1 != null && accessCookie1 != null) {
            return Mono.error(
                    new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "You are already logged in!"
                    )
            );
        }

        return keycloakService.login(request)
                .doOnNext((response) -> {

                    ResponseCookie accessCookie =
                            ResponseCookie.from("access_token", response.accessToken())
                                    .httpOnly(true)
                                    .path("/")
                                    .maxAge(Duration.ofMinutes(5))
                                    .sameSite("Strict")
                                    .build();

                    ResponseCookie refreshTokenCookie =
                            ResponseCookie.from("refresh_token", response.refreshToken())
                                    .httpOnly(true)
                                    .path("/")
                                    .maxAge(Duration.ofDays(7))
                                    .sameSite("Strict")
                                    .build();

                    exchange.getResponse()
                            .addCookie(accessCookie);

                    exchange.getResponse()
                            .addCookie(refreshTokenCookie);
                });
    }

    public Mono<Void> logout(ServerWebExchange exchange) {
        HttpCookie refreshCookie =
                exchange.getRequest()
                        .getCookies()
                        .getFirst("refresh_token");

        if (refreshCookie == null) {
            return Mono.error(
                    new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Refresh token not found"
                    )
            );
        }

        return keycloakService.logout(refreshCookie.getValue())
                .then(Mono.fromRunnable(() -> {

                    ResponseCookie accessCookie =
                            ResponseCookie.from("access_token", "")
                                    .httpOnly(true)
                                    .path("/")
                                    .maxAge(0)
                                    .build();

                    ResponseCookie refreshTokenCookie =
                            ResponseCookie.from("refresh_token", "")
                                    .httpOnly(true)
                                    .path("/")
                                    .maxAge(0)
                                    .build();

                    exchange.getResponse()
                            .addCookie(accessCookie);

                    exchange.getResponse()
                            .addCookie(refreshTokenCookie);
                }));
    }

    public Mono<Void> changePassword(String userId, ChangePasswordRequest request) {
        return keycloakService.changePassword(userId, request.newPassword());
    }
}
