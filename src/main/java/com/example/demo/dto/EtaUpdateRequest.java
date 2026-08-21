package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtaUpdateRequest {
    @NotNull(message = "ETA minutes is required")
    @Min(value = 0, message = "ETA minutes cannot be negative")
    private Integer etaMinutes;
}
