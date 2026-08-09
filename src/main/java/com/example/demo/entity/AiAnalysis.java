package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="ai_analysis")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AiAnalysis {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="incident_id", nullable=false, unique=true)
    private Incident incident;

    @Column(length=60)
    private String incidentClass;

    @Column(length=20)
    private String severity;

    private Double confidenceScore;

    private Boolean vehicleDamage;
    private Boolean fireDetected;
    private Boolean smokeDetected;
    private Boolean personsDetected;
    private Boolean possibleInjury;
    private Integer vehicleCount;

    @Column(columnDefinition="TEXT")
    private String aiSummary;

    @Column(columnDefinition="TEXT")
    private String recommendedAction;

    @Column(length=100)
    private String modelName;

    private LocalDateTime analyzedAt;

    @PrePersist
    void prePersist() { analyzedAt = LocalDateTime.now(); }

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
