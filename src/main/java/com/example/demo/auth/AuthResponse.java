package com.example.demo.auth;

import lombok.Getter;

@Getter
public class AuthResponse {

    private String token;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String role;

    public AuthResponse() {
    }

    public AuthResponse(String token, Long userId, String fullName, String email, String phone, String role) {
        this.token = token;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }
}