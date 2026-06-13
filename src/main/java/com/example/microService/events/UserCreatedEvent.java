package com.example.microService.events;

public record UserCreatedEvent(String userId, String email, String firstName, String lastName, String phone) {
}