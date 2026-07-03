package com.example.microService.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {
    private final ReactiveJwtDecoder jwtDecoder;

    public Mono<String> extractUserId(String accessToken) {
        return jwtDecoder.decode(accessToken).map(Jwt::getSubject);
    }
}
