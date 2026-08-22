package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyTrackingResponse {
    private Long emergencyId;
    private String overallStatus;
    private LocalDateTime createdAt;
    private List<RescueResponseResponse> activeResponses;
    private List<ResponseTimelineEventResponse> timeline;
}
