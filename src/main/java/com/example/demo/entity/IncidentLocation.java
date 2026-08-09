package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="incident_locations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IncidentLocation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="incident_id", nullable=false, unique=true)
    private Incident incident;

    @Column(nullable=false)
    private Double latitude;

    @Column(nullable=false)
    private Double longitude;

    @Column(length=500)
    private String address;

    private Double accuracy;
    private LocalDateTime capturedAt;

    @PrePersist
    void prePersist() { if (capturedAt == null) capturedAt = LocalDateTime.now(); }

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
