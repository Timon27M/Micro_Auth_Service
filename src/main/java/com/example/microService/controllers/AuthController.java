package com.example.microService.controllers;

import com.example.microService.dto.auth.changePassword.ChangePasswordRequest;
import com.example.microService.dto.auth.login.LoginRequest;
import com.example.microService.dto.auth.register.RegisterRequest;
import com.example.microService.dto.global.DefaultSuccessResponse;
import com.example.microService.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<DefaultSuccessResponse> register(@RequestBody RegisterRequest registerRequest) {
        return authService.register(registerRequest)
                .thenReturn(new DefaultSuccessResponse());
    }

    @PostMapping("/login")
    public Mono<DefaultSuccessResponse> login(ServerWebExchange exchange, @RequestBody LoginRequest loginRequest) {
        return authService.login(exchange, loginRequest).thenReturn(new DefaultSuccessResponse());
    }

    @PostMapping("/logout")
    public Mono<DefaultSuccessResponse> logout(ServerWebExchange exchange) {
        return authService.logout(exchange).thenReturn(new DefaultSuccessResponse());
    }

    @GetMapping("/update-tokens")
    public Mono<DefaultSuccessResponse> updateTokens(ServerWebExchange exchange) {
        return authService.updateTokens(exchange).thenReturn(new DefaultSuccessResponse());
    }

    @PostMapping("/change-password")
    public Mono<DefaultSuccessResponse> changePassword(@RequestBody ChangePasswordRequest changePasswordRequest, Authentication authentication) {

        String userId = ((JwtAuthenticationToken) authentication).getToken().getSubject();

        return authService.changePassword(userId, changePasswordRequest).thenReturn(new DefaultSuccessResponse());
    }
}
