package com.example.demo.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {

    private String token;

    private Long userId;

    private String fullName;

    private String email;

    private String phone;

    private String role;
}