package com.example.demo.service;

import com.example.demo.dto.AiAnalysisResponse;

public interface AiAnalysisService {

    /**
     * Run AI analysis on all evidence belonging to the given emergency.
     */
    AiAnalysisResponse analyzeEmergency(String userEmail, Long emergencyId);

    /**
     * Get the latest completed AI analysis for the given emergency.
     */
    AiAnalysisResponse getAnalysisByEmergencyId(String userEmail, Long emergencyId);
}
