package com.example.demo.controller;

import com.example.demo.dto.EmergencyRequest;
import com.example.demo.dto.EmergencyResponse;
import com.example.demo.service.EmergencyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/emergencies")
public class EmergencyController {

    private final EmergencyService service;

    public EmergencyController(EmergencyService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EmergencyResponse> createEmergency(
            Authentication authentication,
            @Valid @RequestBody EmergencyRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createEmergency(
                        authentication.getName(),
                        request));
    }

    @GetMapping
    public ResponseEntity<List<EmergencyResponse>> getMyEmergencies(
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getMyEmergencies(
                        authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmergencyResponse> getEmergencyById(
            Authentication authentication,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getEmergencyById(
                        authentication.getName(),
                        id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<EmergencyResponse> updateStatus(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        return ResponseEntity.ok(
                service.updateStatus(
                        authentication.getName(),
                        id,
                        request.get("status")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmergency(
            Authentication authentication,
            @PathVariable Long id) {

        service.deleteEmergency(
                authentication.getName(),
                id);

        return ResponseEntity.noContent().build();
    }
}