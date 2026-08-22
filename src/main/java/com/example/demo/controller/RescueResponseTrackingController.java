package com.example.demo.controller;

import com.example.demo.dto.EmergencyTrackingResponse;
import com.example.demo.service.AuthorityResponseWorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class RescueResponseTrackingController {

    private final AuthorityResponseWorkflowService workflowService;

    @GetMapping("/emergencies/{emergencyId}")
    public ResponseEntity<EmergencyTrackingResponse> getEmergencyTracking(
            @PathVariable Long emergencyId,
            Authentication authentication) {
        return ResponseEntity.ok(workflowService.getEmergencyTracking(emergencyId, authentication.getName()));
    }
}
