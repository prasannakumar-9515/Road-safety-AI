package com.example.demo.controller;

import com.example.demo.dto.DeviceTokenRequest;
import com.example.demo.entity.DeviceToken;
import com.example.demo.entity.User;
import com.example.demo.repository.DeviceTokenRepository;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/device-tokens")
public class DeviceTokenController {

    private final DeviceTokenRepository tokenRepository;
    private final UserRepository userRepository;

    public DeviceTokenController(DeviceTokenRepository tokenRepository, UserRepository userRepository) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<DeviceToken> registerToken(
            Authentication authentication,
            @Valid @RequestBody DeviceTokenRequest request) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Check if token already exists to prevent duplicate active tokens
        Optional<DeviceToken> existingTokenOpt = tokenRepository.findByToken(request.getToken());
        DeviceToken tokenEntity;

        if (existingTokenOpt.isPresent()) {
            tokenEntity = existingTokenOpt.get();
            // Reuse/update token ownership
            tokenEntity.setUser(user);
            tokenEntity.setPlatform(request.getPlatform().toUpperCase());
            tokenEntity.setActive(true);
            tokenEntity.setLastUsedAt(LocalDateTime.now());
            tokenEntity.setUpdatedAt(LocalDateTime.now());
        } else {
            tokenEntity = DeviceToken.builder()
                    .user(user)
                    .token(request.getToken())
                    .platform(request.getPlatform().toUpperCase())
                    .active(true)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .lastUsedAt(LocalDateTime.now())
                    .build();
        }

        DeviceToken saved = tokenRepository.save(tokenEntity);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteTokenById(
            Authentication authentication,
            @PathVariable Long id) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        DeviceToken tokenEntity = tokenRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Device token not found with ID: " + id));

        // Ownership validation
        if (!tokenEntity.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Not authorized to delete this device token");
        }

        // We can either set it inactive or delete it. Let's delete it or mark inactive.
        // The prompt says: "Delete/deactivate device token" and "mark it inactive" on
        // invalid.
        // Let's delete it for the DELETE endpoint to match the command name
        // deleteToken.
        tokenRepository.delete(tokenEntity);
        return ResponseEntity.noContent().build();
    }
}
