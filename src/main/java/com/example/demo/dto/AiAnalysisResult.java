package com.example.demo.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiAnalysisResult {

    private Boolean incidentDetected;
    private List<String> incidentTypes;
    private String severity;
    private Double severityScore;
    private Double confidenceScore;
    private Integer vehicleCount;
    private Integer personsDetected;
    private String vehicleDamage;
    private Boolean fireDetected;
    private Boolean smokeDetected;
    private Boolean roadObstructionDetected;
    private Boolean possibleInjury;
    private List<String> hazards;
    private String aiSummary;
    private List<String> recommendedServices;
    private String recommendedAction;
    private String modelName;
    private Long processingTimeMs;
}
