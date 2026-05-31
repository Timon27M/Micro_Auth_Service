package com.example.microService.controllers;

import com.example.microService.dto.auth.register.RegisterRequest;
import com.example.microService.dto.global.DefaultSuccessResponse;
import com.example.microService.services.AuthService;
import com.example.microService.services.KeycloakService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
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
}
