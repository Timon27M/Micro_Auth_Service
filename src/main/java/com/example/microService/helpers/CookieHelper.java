package com.example.microService.helpers;

import org.springframework.http.HttpCookie;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.time.Duration;

@Component
public class CookieHelper {

    public static ResponseCookie buildAccessTokenCookie(String token, long expiresIn) {
        return ResponseCookie.from("access_token", token)
                .httpOnly(true)
                .path("/")
                .maxAge(Duration.ofSeconds(expiresIn))
                .sameSite("Strict")
                .build();
    }

    public static ResponseCookie buildRefreshTokenCookie(String token, long expiresIn) {
        return ResponseCookie.from("refresh_token", token)
                .httpOnly(true)
                .path("/")
                .maxAge(Duration.ofSeconds(expiresIn))
                .sameSite("Strict")
                .build();
    }

    public static HttpCookie getCookieValue(ServerWebExchange exchange, String key) {
        return exchange.getRequest().getCookies().getFirst(key);
    }
}
