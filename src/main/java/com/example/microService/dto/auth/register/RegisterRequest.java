package com.example.microService.dto.auth.register;

public record RegisterRequest(
        String email,
        String password,
        String firstName,
        String lastName,
        String phone
) {
}
