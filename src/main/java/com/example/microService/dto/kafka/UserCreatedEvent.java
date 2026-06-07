package com.example.microService.dto.kafka;

public record UserCreatedEvent(String userId, String email, String firstName, String lastName, String phone) {
}