package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="incident_authorities")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IncidentAuthority {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="incident_id", nullable=false)
    private Incident incident;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="authority_id", nullable=false)
    private Authority authority;

    @Column(length=30)
    private String notificationStatus; // PENDING, SENT, DELIVERED, FAILED, ACCEPTED

    private Integer priority;
    private LocalDateTime notifiedAt;
    private LocalDateTime acceptedAt;
	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
