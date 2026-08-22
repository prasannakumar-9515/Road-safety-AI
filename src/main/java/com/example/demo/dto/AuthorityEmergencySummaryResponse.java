package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorityEmergencySummaryResponse {
    private Long emergencyId;
    private String emergencyType;
    private String severity;
    private String address;
    private String recommendedServices;
    private LocalDateTime notifiedAt;
    private String responseStatus;
}
