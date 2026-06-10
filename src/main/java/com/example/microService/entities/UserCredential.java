package com.example.microService.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Data
@Table("user_credentials")
public class UserCredential {

    @Id
    @Column("id")
    private UUID id;

    @Column("phone")
    private String phone;

    @Column("email")
    private String email;

    public UserCredential(String phone, String email) {
        this.phone = phone;
        this.email = email;
    }
}