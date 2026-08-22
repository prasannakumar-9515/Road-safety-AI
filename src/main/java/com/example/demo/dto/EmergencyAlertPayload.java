package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyAlertPayload {
    private Long emergencyId;
    private String incidentTypes;
    private String severity;
    private Double severityScore;
    private String aiSummary;
    private String recommendedServices;
    private Double latitude;
    private Double longitude;
    private String formattedAddress;
    private String vehicleNumber;
    private LocalDateTime createdAt;
    private String deepLink;
}
