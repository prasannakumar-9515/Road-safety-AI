package com.example.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyNotificationRecipientResult {
    private String recipientType; // EMERGENCY_CONTACT, AUTHORITY, USER, ADMIN
    private Long recipientId;
    private String recipientName;
    private String channel; // PUSH, SMS, WHATSAPP, EMAIL
    private String status; // SENT, FAILED, PUSH_UNAVAILABLE
    private String errorMessage;
}
