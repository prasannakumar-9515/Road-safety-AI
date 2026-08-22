package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emergency_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Emergency emergency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_user_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User recipientUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "authority_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Authority authority;

    @Column(nullable = false, length = 30)
    private String notificationType; // PUSH, SMS, WHATSAPP, EMAIL, SYSTEM

    @Column(length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(length = 30)
    private String deliveryStatus; // PENDING, SENT, DELIVERED, FAILED, READ

    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;

    public Long getEmergencyId() {
        return emergency != null ? emergency.getId() : null;
    }

    public Long getRecipientUserId() {
        return recipientUser != null ? recipientUser.getId() : null;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
