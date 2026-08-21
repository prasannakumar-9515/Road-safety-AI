package com.example.demo.service;

import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResponseStatusTransitionService {

    private static final Map<String, List<String>> ALLOWED_TRANSITIONS = new HashMap<>();

    static {
        // IncidentAuthority status transitions
        ALLOWED_TRANSITIONS.put("NOTIFIED", Arrays.asList("PENDING_ACCEPTANCE", "ACCEPTED", "REJECTED"));
        ALLOWED_TRANSITIONS.put("PENDING_ACCEPTANCE", Arrays.asList("ACCEPTED", "REJECTED"));

        // RescueResponse status transitions
        ALLOWED_TRANSITIONS.put("ACCEPTED", Arrays.asList("RESPONDER_ASSIGNED", "CANCELLED"));
        ALLOWED_TRANSITIONS.put("RESPONDER_ASSIGNED", Arrays.asList("EN_ROUTE", "CANCELLED"));
        ALLOWED_TRANSITIONS.put("EN_ROUTE", Arrays.asList("ARRIVED", "CANCELLED"));
        ALLOWED_TRANSITIONS.put("ARRIVED", Arrays.asList("RESOLVED", "CANCELLED"));
    }

    public void validateTransition(String currentStatus, String targetStatus) {
        if (currentStatus == null || targetStatus == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        if (currentStatus.equals(targetStatus)) {
            // Idempotent state transition is always allowed
            return;
        }

        List<String> allowed = ALLOWED_TRANSITIONS.get(currentStatus.toUpperCase());
        if (allowed == null || !allowed.contains(targetStatus.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Invalid status transition from " + currentStatus + " to " + targetStatus);
        }
    }
}
