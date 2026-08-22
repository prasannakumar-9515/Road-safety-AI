package com.example.demo.service;

import com.example.demo.dto.*;
import java.util.List;

public interface AuthorityResponseWorkflowService {

    List<AuthorityEmergencySummaryResponse> getInbox(String userEmail);

    AuthorityEmergencyDetailResponse getEmergencyDetail(Long emergencyId, String userEmail);

    RescueResponseResponse acceptEmergency(Long emergencyId, String userEmail);

    void rejectEmergency(Long emergencyId, EmergencyRejectRequest request, String userEmail);

    RescueResponseResponse assignResponder(Long emergencyId, ResponderAssignmentRequest request, String userEmail);

    RescueResponseResponse updateStatus(Long responseId, String newStatus, String userEmail);

    EmergencyTrackingResponse getEmergencyTracking(Long emergencyId, String userEmail);

    RescueResponseResponse getResponseDetail(Long responseId, String userEmail);

    RescueResponseResponse updateLocation(Long responseId, Double latitude, Double longitude, String userEmail);

    RescueResponseResponse updateEta(Long responseId, Integer etaMinutes, String userEmail);
}
