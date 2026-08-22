package com.example.demo.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyLocationResponse {
    private Long emergencyId;
    private Double latitude;
    private Double longitude;
    private String formattedAddress;
    private LocalDateTime capturedAt;
}
