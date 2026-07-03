package com.example.microService.services;

import com.example.microService.dto.auth.changePassword.ChangePasswordRequest;
import com.example.microService.dto.auth.login.LoginRequest;
import com.example.microService.dto.auth.register.RegisterRequest;
import com.example.microService.dto.keycloak.KeycloakTokenResponse;
import com.example.microService.grpc.clients.AccountGrpcClient;
import com.example.microService.helpers.CookieHelper;
import com.example.microService.security.JwtTokenProvider;
import com.finflow.events.EventTopics;
import com.finflow.events.user.create.UserCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final KeycloakService keycloakService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final UserCredentialService phoneService;
    private final TransactionalOperator transactionalOperator;
    private final AccountGrpcClient accountGrpcClient;
    private final JwtTokenProvider jwtTokenProvider;

    public Mono<Void> register(RegisterRequest request) {
        return transactionalOperator.transactional(
                        phoneService.savePhone(request.phone(), request.email())
                )
                .then(Mono.defer(() ->
                        keycloakService.register(request)
                                .onErrorResume(e ->
                                        transactionalOperator.transactional(
                                                phoneService.deletePhone(request.phone())
                                        ).then(Mono.error(e))
                                )))
                .flatMap(userId -> {
                    UserCreatedEvent event = new UserCreatedEvent(
                            null,
                            UUID.fromString(userId),
                            request.email(),
                            request.firstName(),
                            request.lastName(),
                            request.phone()
                    );

                    return Mono.fromFuture(
                            kafkaTemplate.send(EventTopics.USER_CREATED, userId, event)
                    ).then();
                });
    }

    public Mono<KeycloakTokenResponse> login(ServerWebExchange exchange, LoginRequest request) {
        HttpCookie oldAccessCookie = CookieHelper.getCookieValue(exchange, "access_token");
        HttpCookie oldRefreshCookie = CookieHelper.getCookieValue(exchange, "refresh_token");

        if (oldRefreshCookie != null && oldAccessCookie != null) {
            return Mono.error(
                    new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "You are already logged in!"
                    )
            );
        }

        return keycloakService.login(request)
                .flatMap(response -> {
                    ResponseCookie accessCookie =
                            CookieHelper.buildAccessTokenCookie(response.accessToken(), response.expiresIn());

                    ResponseCookie refreshCookie =
                            CookieHelper.buildRefreshTokenCookie(response.refreshToken(), response.refreshExpiresIn());

                    exchange.getResponse().addCookie(accessCookie);
                    exchange.getResponse().addCookie(refreshCookie);

                    return jwtTokenProvider.extractUserId(response.accessToken())
                            .doOnNext(userId ->
                                    Schedulers.boundedElastic().schedule(() ->
                                            accountGrpcClient.addToCacheAccountData(UUID.fromString(userId))
                                    ))
                            .thenReturn(response);
                });
    }

    public Mono<KeycloakTokenResponse> updateTokens(ServerWebExchange exchange) {
        HttpCookie refreshCookie = CookieHelper.getCookieValue(exchange, "refresh_token");

        if (refreshCookie == null) {
            return Mono.error(
                    new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Refresh token not found"
                    )
            );
        }

        return keycloakService.updateTokens(refreshCookie.getValue())
                .doOnNext((response) -> {
                    ResponseCookie accessCookie = CookieHelper.buildAccessTokenCookie(response.accessToken(), response.expiresIn());
                    ResponseCookie refreshTokenCookie = CookieHelper.buildRefreshTokenCookie(response.refreshToken(), response.refreshExpiresIn());

                    exchange.getResponse()
                            .addCookie(accessCookie);

                    exchange.getResponse()
                            .addCookie(refreshTokenCookie);
                });
    }

    public Mono<Void> logout(ServerWebExchange exchange) {
        HttpCookie refreshCookie = CookieHelper.getCookieValue(exchange, "refresh_token");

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
                    ResponseCookie accessCookie = CookieHelper.buildAccessTokenCookie("", 0);
                    ResponseCookie refreshTokenCookie = CookieHelper.buildRefreshTokenCookie("", 0);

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
