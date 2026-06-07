package com.example.microService.components;

import org.springframework.http.HttpCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class CookieServerBearerTokenConverter implements ServerAuthenticationConverter {

    @Override
    public Mono<Authentication> convert(ServerWebExchange exchange) {
        HttpCookie cookie =
                exchange.getRequest()
                        .getCookies()
                        .getFirst("access_token");

        if (cookie == null) {
            return Mono.empty();
        }

        return Mono.just(
                new BearerTokenAuthenticationToken(
                        cookie.getValue()
                )
        );
    }
}
