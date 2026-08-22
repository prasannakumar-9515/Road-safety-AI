package com.example.demo.dto;

import lombok.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyRejectRequest {
    @NotBlank(message = "Reason is required")
    @Size(max = 250, message = "Reason cannot exceed 250 characters")
    private String reason;
}
