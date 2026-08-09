package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="incident_id")
    private Incident incident;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="recipient_user_id")
    private User recipientUser;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="authority_id")
    private Authority authority;

    @Column(nullable=false, length=30)
    private String notificationType; // PUSH, SMS, WHATSAPP, EMAIL, SYSTEM

    @Column(columnDefinition="TEXT")
    private String message;

    @Column(length=30)
    private String deliveryStatus; // PENDING, SENT, DELIVERED, FAILED, READ

    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
