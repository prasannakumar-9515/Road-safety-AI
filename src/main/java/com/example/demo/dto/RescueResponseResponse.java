package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RescueResponseResponse {
    private Long responseId;
    private Long emergencyId;
    private Long authorityId;
    private String authorityName;
    private String authorityType;
    private String responderName;
    private String responderContact;
    private String vehicleNumber;
    private String status;
    private LocalDateTime assignedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime departedAt;
    private LocalDateTime arrivedAt;
    private LocalDateTime completedAt;
    private Integer etaMinutes;

    // Durations/Latencies (in seconds)
    private Long dispatchLatencySeconds;
    private Long travelDurationSeconds;
    private Long totalResolutionTimeSeconds;
}
