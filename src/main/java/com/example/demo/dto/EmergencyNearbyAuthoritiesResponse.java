package com.example.demo.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyNearbyAuthoritiesResponse {
    private Long emergencyId;
    private EmergencyLocationResponse location;
    private String severity;
    private List<String> requiredServiceTypes;
    private List<NearbyAuthorityResponse> nearbyAuthorities;
    private List<String> warnings;
}
