//package com.example.microService.controllers;
//
//import com.example.microService.components.KeycloakTokenClient;
//import com.example.microService.dto.keycloak.KeycloakTokenResponse;
//import com.example.microService.services.KeycloakService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import reactor.core.publisher.Mono;
//
//@RestController
//@RequestMapping("/test/keycloak")
//@RequiredArgsConstructor
//public class KeycloakTestController {
//
//    private final KeycloakTokenClient tokenClient;
//    private final KeycloakService keycloakService;
//
//    @PostMapping("/token")
//    public Mono<ResponseEntity<String>> getToken(
//            @RequestParam String email,
//            @RequestParam String password
//    ) {
//        return keycloakService.getToken(email, password)
//                .map(ResponseEntity::ok);
//    }
//}