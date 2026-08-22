package com.example.demo.controller;

import com.example.demo.dto.EvidenceResponse;
import com.example.demo.service.EvidenceService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/evidence")
public class EvidenceController {

    private final EvidenceService evidenceService;

    public EvidenceController(EvidenceService evidenceService) {
        this.evidenceService = evidenceService;
    }

    @PostMapping("/{emergencyId}")
    public ResponseEntity<EvidenceResponse> uploadEvidence(
            Authentication authentication,
            @PathVariable Long emergencyId,
            @RequestParam("file") MultipartFile file) {

        EvidenceResponse response = evidenceService.uploadEvidence(
                authentication.getName(),
                emergencyId,
                file
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{emergencyId}")
    public ResponseEntity<List<EvidenceResponse>> getEvidence(
            Authentication authentication,
            @PathVariable Long emergencyId) {

        return ResponseEntity.ok(
                evidenceService.getEvidenceByEmergency(
                        authentication.getName(),
                        emergencyId
                )
        );
    }
}