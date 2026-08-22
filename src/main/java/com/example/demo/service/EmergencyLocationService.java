package com.example.demo.service;

import com.example.demo.dto.EmergencyLocationRequest;
import com.example.demo.dto.EmergencyLocationResponse;
import com.example.demo.dto.EmergencyNearbyAuthoritiesResponse;

public interface EmergencyLocationService {
    /**
     * Authenticates and saves/updates coordinates for an emergency.
     * Validates that the latitude/longitude parameters are within valid boundaries.
     */
    EmergencyLocationResponse saveLocation(String userEmail, Long emergencyId, EmergencyLocationRequest request);

    /**
     * Retrieves stored GPS coordinates and geocoded address details of an
     * emergency.
     */
    EmergencyLocationResponse getLocation(String userEmail, Long emergencyId);

    /**
     * Finds nearby emergency authorities matching the AI-recommended departments.
     */
    EmergencyNearbyAuthoritiesResponse getNearbyAuthorities(String userEmail, Long emergencyId, Double radiusKm);
}
