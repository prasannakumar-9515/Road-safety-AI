package com.example.demo.controller;

import com.example.demo.dto.AiAnalysisResponse;
import com.example.demo.service.AiAnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai-analysis")
public class AiAnalysisController {

    private final AiAnalysisService aiAnalysisService;

    public AiAnalysisController(AiAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    /**
     * Run AI analysis on all evidence for the given emergency.
     */
    @PostMapping("/emergency/{emergencyId}")
    public ResponseEntity<AiAnalysisResponse> analyzeEmergency(
            Authentication authentication,
            @PathVariable Long emergencyId) {

        AiAnalysisResponse response = aiAnalysisService.analyzeEmergency(
                authentication.getName(),
                emergencyId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get the latest completed AI analysis for the given emergency.
     */
    @GetMapping("/emergency/{emergencyId}")
    public ResponseEntity<AiAnalysisResponse> getAnalysis(
            Authentication authentication,
            @PathVariable Long emergencyId) {

        AiAnalysisResponse response = aiAnalysisService.getAnalysisByEmergencyId(
                authentication.getName(),
                emergencyId);

        return ResponseEntity.ok(response);
    }
}
