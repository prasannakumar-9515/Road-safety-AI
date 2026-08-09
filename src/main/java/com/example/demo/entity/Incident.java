package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="incidents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Incident {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, length=40)
    private String incidentCode;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="vehicle_id")
    private Vehicle vehicle;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="reported_by")
    private User reportedBy;

    @Column(nullable=false, length=30)
    private String incidentStatus; // REPORTED, ANALYZING, AUTHORITY_NOTIFIED, ACCEPTED, EN_ROUTE, ARRIVED, RESOLVED, CANCELLED

    @Column(length=20)
    private String severity; // MINOR, MODERATE, CRITICAL

    @Column(columnDefinition="TEXT")
    private String description;

    private LocalDateTime reportedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (reportedAt == null) reportedAt = createdAt;
    }

    @PreUpdate
    void preUpdate() { updatedAt = LocalDateTime.now(); }

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
