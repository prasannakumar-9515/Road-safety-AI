package com.example.demo.dto;

import lombok.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponderAssignmentRequest {
    @NotBlank(message = "Responder name is required")
    private String responderName;

    @NotBlank(message = "Responder contact is required")
    private String responderContact;

    @NotBlank(message = "Vehicle number is required")
    private String vehicleNumber;

    @NotNull(message = "ETA is required")
    private Integer etaMinutes;
}
