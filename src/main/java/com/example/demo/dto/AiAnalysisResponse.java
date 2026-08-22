package com.example.demo.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiAnalysisResponse {

    private Long analysisId;
    private Long emergencyId;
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
    private List<String> recommendedServices;
    private String aiSummary;
    private String recommendedAction;
    private String status;
    private String modelName;
    private Long processingTimeMs;
    private LocalDateTime analyzedAt;
    private List<String> warnings;
}
