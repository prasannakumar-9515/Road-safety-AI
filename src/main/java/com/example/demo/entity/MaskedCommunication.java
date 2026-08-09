package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="masked_communications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaskedCommunication {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="incident_id")
    private Incident incident;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="caller_id")
    private User caller;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="receiver_id")
    private User receiver;

    @Column(length=30)
    private String maskedNumber;

    @Column(nullable=false, length=20)
    private String communicationType; // CALL, SMS, CHAT

    @Column(length=30)
    private String status; // INITIATED, ACTIVE, COMPLETED, FAILED

    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
