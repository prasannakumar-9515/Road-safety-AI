package com.example.demo.controller;

import com.example.demo.dto.LocationUpdateRequest;
import com.example.demo.dto.EtaUpdateRequest;
import com.example.demo.dto.RescueResponseResponse;
import com.example.demo.service.AuthorityResponseWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/responses")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class RescueResponsePatchController {

    private final AuthorityResponseWorkflowService workflowService;

    @PatchMapping("/{responseId}/location")
    public ResponseEntity<RescueResponseResponse> updateLocation(
            @PathVariable Long responseId,
            @Valid @RequestBody LocationUpdateRequest request,
            Authentication authentication) {
        RescueResponseResponse response = workflowService.updateLocation(
                responseId,
                request.getLatitude(),
                request.getLongitude(),
                authentication.getName());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{responseId}/eta")
    public ResponseEntity<RescueResponseResponse> updateEta(
            @PathVariable Long responseId,
            @Valid @RequestBody EtaUpdateRequest request,
            Authentication authentication) {
        RescueResponseResponse response = workflowService.updateEta(
                responseId,
                request.getEtaMinutes(),
                authentication.getName());
        return ResponseEntity.ok(response);
    }
}
