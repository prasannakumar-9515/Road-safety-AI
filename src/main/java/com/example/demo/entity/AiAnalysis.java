package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_analysis")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "emergency_id", nullable = false)
    private Long emergencyId;

    @Column(name = "incident_detected")
    private Boolean incidentDetected;

    @Column(name = "incident_types", length = 500)
    private String incidentTypes;

    @Column(name = "severity", length = 20)
    private String severity;

    @Column(name = "severity_score")
    private Double severityScore;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "vehicle_count")
    private Integer vehicleCount;

    @Column(name = "persons_detected")
    private Integer personsDetected;

    @Column(name = "vehicle_damage", length = 20)
    private String vehicleDamage;

    @Column(name = "fire_detected")
    private Boolean fireDetected;

    @Column(name = "smoke_detected")
    private Boolean smokeDetected;

    @Column(name = "road_obstruction_detected")
    private Boolean roadObstructionDetected;

    @Column(name = "possible_injury")
    private Boolean possibleInjury;

    @Column(name = "hazards", length = 1000)
    private String hazards;

    @Column(name = "recommended_services", length = 500)
    private String recommendedServices;

    @Column(name = "ai_summary", columnDefinition = "TEXT")
    private String aiSummary;

    @Column(name = "recommended_action", length = 1000)
    private String recommendedAction;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "model_name", length = 100)
    private String modelName;

    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    @Column(name = "voice_transcript", columnDefinition = "TEXT")
    private String voiceTranscript;

    @Column(name = "modalities_used", length = 200)
    private String modalitiesUsed;

    @Column(name = "evidence_count")
    private Integer evidenceCount;

    @Column(name = "warnings", columnDefinition = "TEXT")
    private String warnings;

    @Column(name = "analyzed_at")
    private LocalDateTime analyzedAt;

    @PrePersist
    protected void onCreate() {
        if (analyzedAt == null) {
            analyzedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = "PENDING";
        }
    }
}
