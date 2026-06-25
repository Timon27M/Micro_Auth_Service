package com.example.microService.services;

import com.example.microService.entities.UserCredential;
import com.example.microService.repositories.UserCredentialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCredentialService {
    private final UserCredentialRepository phoneRepository;

    public Mono<UserCredential> savePhone(String phoneNumber, String email) {
        return validatePhone(phoneNumber)
                .then(validateEmail(email))
                .then(checkPhoneUniqueness(phoneNumber))
                .then(checkEmailUniqueness(email))
                .then(Mono.fromCallable(() -> new UserCredential(phoneNumber, email)))
                .flatMap(phoneRepository::save)
                .doOnSuccess(user -> log.info("UserCredentail created: {}", user))
                .doOnError(error -> log.error("Error creating UserCredentail: {}", error.getMessage()));
    }

    public Mono<UserCredential> deletePhone(String phoneNumber) {
        return validatePhone(phoneNumber)
                .then(checkPhoneExists(phoneNumber))
                .then(phoneRepository.deleteUserCredentialByPhone(phoneNumber));
    }

    private Mono<Void> validatePhone(String phone) {
        if (phone == null || !phone.matches("^[0-9]{12}$")) {
            return Mono.error(new IllegalArgumentException("Invalid phone format. Must be 12 digits"));
        }
        return Mono.empty();
    }

    private Mono<Void> validateEmail(String email) {
        if (email == null ||
                !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            return Mono.error(
                    new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid email format"
                    )
            );
        }

        return Mono.empty();
    }

    private Mono<Void> checkPhoneUniqueness(String phone) {
        return phoneRepository.existsByPhone(phone)
                .flatMap(exists -> exists
                        ? Mono.error(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Phone already exists"
                ))
                        : Mono.empty());
    }

    private Mono<Void> checkEmailUniqueness(String email) {
        return phoneRepository.existsByEmail(email)
                .flatMap(exists -> exists
                        ? Mono.error(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already exists"
                ))
                        : Mono.empty());
    }

    private Mono<Void> checkPhoneExists(String phoneNumber) {
        return phoneRepository.existsByPhone(phoneNumber)
                .flatMap(exists -> !exists
                        ? Mono.error(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already exists"
                ))
                        : Mono.empty());
    }

}
