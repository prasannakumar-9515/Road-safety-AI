
package com.example.demo.service;

import com.example.demo.dto.EmergencyRequest;
import com.example.demo.dto.EmergencyResponse;

import java.util.List;

public interface EmergencyService {

    EmergencyResponse createEmergency(
            String userEmail,
            EmergencyRequest request);

    List<EmergencyResponse> getMyEmergencies(
            String userEmail);

    EmergencyResponse getEmergencyById(
            String userEmail,
            Long id);

    EmergencyResponse updateStatus(
            String userEmail,
            Long id,
            String status);

    void deleteEmergency(
            String userEmail,
            Long id);
}