package com.example.demo.auth;

import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Override
    public AuthResponse register(RegisterRequest request) {
        // registration logic
        return null;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // login logic
        return null;
    }
}