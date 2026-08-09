package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="rescue_responses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RescueResponse {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="incident_id", nullable=false)
    private Incident incident;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="authority_id", nullable=false)
    private Authority authority;

    private String responderName;
    private String responderContact;

    @Column(length=30)
    private String status; // ASSIGNED, ACCEPTED, EN_ROUTE, ARRIVED, RESOLVED, CANCELLED

    private LocalDateTime assignedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime departedAt;
    private LocalDateTime arrivedAt;
    private LocalDateTime completedAt;
    private Integer etaMinutes;
	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
