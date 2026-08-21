package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponderLocationUpdatePayload {
    private Long responseId;
    private Long emergencyId;
    private Double latitude;
    private Double longitude;
    private LocalDateTime locationUpdatedAt;
}
