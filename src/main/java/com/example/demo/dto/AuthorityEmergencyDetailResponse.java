package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorityEmergencyDetailResponse {
    private Long emergencyId;
    private String emergencyType;
    private String severity;
    private Double latitude;
    private Double longitude;
    private String address;
    private String description;
    private LocalDateTime createdAt;

    // Vehicle & Reporter info
    private String vehicleNumber;
    private String reporterName;
    private String reporterPhone;

    // AI Analysis Details
    private String aiSummary;
    private List<String> recommendedServices;

    // Status
    private String notificationStatus;
    private String responseStatus;
    private LocalDateTime notifiedAt;
    private LocalDateTime acceptedAt;
    private String reason;
}
