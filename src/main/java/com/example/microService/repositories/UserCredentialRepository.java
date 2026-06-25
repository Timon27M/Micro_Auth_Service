package com.example.microService.repositories;

import com.example.microService.entities.UserCredential;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserCredentialRepository extends R2dbcRepository<UserCredential, UUID> {
    Mono<UserCredential> findByPhone(String phone);

    Mono<Boolean> existsByPhone(String phone);
    Mono<Boolean> existsByEmail(String email);

    Mono<UserCredential> deleteUserCredentialByPhone(String email);
}
