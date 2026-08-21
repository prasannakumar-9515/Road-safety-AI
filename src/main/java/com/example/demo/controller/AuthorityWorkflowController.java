package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.AuthorityResponseWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authority")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AUTHORITY')")
public class AuthorityWorkflowController {

    private final AuthorityResponseWorkflowService workflowService;

    @GetMapping("/inbox")
    public ResponseEntity<List<AuthorityEmergencySummaryResponse>> getInbox(Authentication authentication) {
        return ResponseEntity.ok(workflowService.getInbox(authentication.getName()));
    }

    @GetMapping("/emergencies/{emergencyId}")
    public ResponseEntity<AuthorityEmergencyDetailResponse> getEmergencyDetail(
            @PathVariable Long emergencyId,
            Authentication authentication) {
        return ResponseEntity.ok(workflowService.getEmergencyDetail(emergencyId, authentication.getName()));
    }

    @PostMapping("/emergencies/{emergencyId}/accept")
    public ResponseEntity<RescueResponseResponse> acceptEmergency(
            @PathVariable Long emergencyId,
            Authentication authentication) {
        return ResponseEntity.ok(workflowService.acceptEmergency(emergencyId, authentication.getName()));
    }

    @PostMapping("/emergencies/{emergencyId}/reject")
    public ResponseEntity<Void> rejectEmergency(
            @PathVariable Long emergencyId,
            @Valid @RequestBody EmergencyRejectRequest request,
            Authentication authentication) {
        workflowService.rejectEmergency(emergencyId, request, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/emergencies/{emergencyId}/assign-responder")
    public ResponseEntity<RescueResponseResponse> assignResponder(
            @PathVariable Long emergencyId,
            @Valid @RequestBody ResponderAssignmentRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(workflowService.assignResponder(emergencyId, request, authentication.getName()));
    }

    @PatchMapping("/responses/{responseId}/status")
    public ResponseEntity<RescueResponseResponse> updateStatus(
            @PathVariable Long responseId,
            @RequestParam String status,
            Authentication authentication) {
        return ResponseEntity.ok(workflowService.updateStatus(responseId, status, authentication.getName()));
    }
}
