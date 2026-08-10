
package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyResponse {

    private Long id;

    private Long userId;

    private Long vehicleId;

    private String vehicleNumber;

    private String emergencyType;

    private String description;

    private Double latitude;

    private Double longitude;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}