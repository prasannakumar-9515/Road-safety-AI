package com.example.demo.controller;

import com.example.demo.dto.EmergencyLocationRequest;
import com.example.demo.dto.EmergencyLocationResponse;
import com.example.demo.dto.EmergencyNearbyAuthoritiesResponse;
import com.example.demo.service.EmergencyLocationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emergencies")
public class EmergencyLocationController {

    private final EmergencyLocationService locationService;

    public EmergencyLocationController(EmergencyLocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping("/{emergencyId}/location")
    public ResponseEntity<EmergencyLocationResponse> saveLocation(
            Authentication authentication,
            @PathVariable Long emergencyId,
            @Valid @RequestBody EmergencyLocationRequest request) {

        EmergencyLocationResponse response = locationService.saveLocation(
                authentication.getName(),
                emergencyId,
                request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{emergencyId}/location")
    public ResponseEntity<EmergencyLocationResponse> getLocation(
            Authentication authentication,
            @PathVariable Long emergencyId) {

        EmergencyLocationResponse response = locationService.getLocation(
                authentication.getName(),
                emergencyId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{emergencyId}/nearby-authorities")
    public ResponseEntity<EmergencyNearbyAuthoritiesResponse> getNearbyAuthorities(
            Authentication authentication,
            @PathVariable Long emergencyId,
            @RequestParam(required = false) Double radiusKm) {

        EmergencyNearbyAuthoritiesResponse response = locationService.getNearbyAuthorities(
                authentication.getName(),
                emergencyId,
                radiusKm);
        return ResponseEntity.ok(response);
    }
}
