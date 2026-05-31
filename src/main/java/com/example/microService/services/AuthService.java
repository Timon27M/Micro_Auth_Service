package com.example.microService.services;

import com.example.microService.dto.auth.register.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final KeycloakService keycloakService;

    public Mono<Void> register(RegisterRequest request) {
        return keycloakService.register(request);
    }
}
