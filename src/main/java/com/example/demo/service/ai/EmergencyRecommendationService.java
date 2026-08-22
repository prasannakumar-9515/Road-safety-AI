package com.example.demo.service.ai;

import com.example.demo.dto.AiAnalysisResult;
import com.example.demo.enums.RecommendedService;
import com.example.demo.enums.SeverityLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Emergency response recommendation engine.
 * Applies mandatory rules to determine which emergency service categories are
 * required.
 * The AI may recommend services, but this backend validates mandatory rules.
 * Does NOT search for nearby authorities — only outputs service types.
 */
@Service
public class EmergencyRecommendationService {

    private static final Logger log = LoggerFactory.getLogger(EmergencyRecommendationService.class);

    /**
     * Determine required emergency service categories based on analysis result and
     * corrected severity.
     *
     * @param result            AI analysis result
     * @param correctedSeverity backend-validated severity level
     * @return deduplicated list of recommended service category names
     */
    public List<String> determineServices(AiAnalysisResult result, String correctedSeverity) {
        Set<RecommendedService> services = new LinkedHashSet<>();

        // Start with AI-recommended services if valid
        if (result.getRecommendedServices() != null) {
            for (String svc : result.getRecommendedServices()) {
                try {
                    services.add(RecommendedService.valueOf(svc.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    log.warn("Unknown recommended service from AI: {}", svc);
                }
            }
        }

        // Rule 1: possibleInjury → AMBULANCE
        if (Boolean.TRUE.equals(result.getPossibleInjury())) {
            services.add(RecommendedService.AMBULANCE);
            log.debug("Added AMBULANCE: possible injury detected");
        }

        // Rule 2: fireDetected → FIRE_RESCUE
        if (Boolean.TRUE.equals(result.getFireDetected())) {
            services.add(RecommendedService.FIRE_RESCUE);
            log.debug("Added FIRE_RESCUE: fire detected");
        }

        // Rule 3: severity == CRITICAL → AMBULANCE + POLICE
        SeverityLevel severity;
        try {
            severity = SeverityLevel.valueOf(correctedSeverity);
        } catch (Exception e) {
            severity = SeverityLevel.MEDIUM;
        }

        if (severity == SeverityLevel.CRITICAL) {
            services.add(RecommendedService.AMBULANCE);
            services.add(RecommendedService.POLICE);
            log.debug("Added AMBULANCE + POLICE: critical severity");
        }

        // Rule 4: Severe collision → POLICE
        if (isSevereCollision(result)) {
            services.add(RecommendedService.POLICE);
            log.debug("Added POLICE: severe collision detected");
        }

        // Rule 5: Possible serious occupant risk → HOSPITAL
        if (Boolean.TRUE.equals(result.getPossibleInjury())
                && (severity == SeverityLevel.HIGH || severity == SeverityLevel.CRITICAL)) {
            services.add(RecommendedService.HOSPITAL);
            log.debug("Added HOSPITAL: serious occupant risk");
        }

        // Rule 6: Vehicle breakdown without injury → ROADSIDE_ASSISTANCE
        if (isBreakdownWithoutInjury(result)) {
            services.add(RecommendedService.ROADSIDE_ASSISTANCE);
            log.debug("Added ROADSIDE_ASSISTANCE: breakdown without injury");
        }

        // Rule 7: Road obstruction → POLICE and/or ROADSIDE_ASSISTANCE
        if (Boolean.TRUE.equals(result.getRoadObstructionDetected())) {
            services.add(RecommendedService.POLICE);
            services.add(RecommendedService.ROADSIDE_ASSISTANCE);
            log.debug("Added POLICE + ROADSIDE_ASSISTANCE: road obstruction");
        }

        return services.stream()
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    private boolean isSevereCollision(AiAnalysisResult result) {
        if (result.getIncidentTypes() == null)
            return false;

        boolean isAccident = result.getIncidentTypes().stream()
                .anyMatch(t -> "ACCIDENT".equalsIgnoreCase(t));
        boolean isSevere = "SEVERE".equalsIgnoreCase(result.getVehicleDamage())
                || "MODERATE".equalsIgnoreCase(result.getVehicleDamage());

        return isAccident && isSevere;
    }

    private boolean isBreakdownWithoutInjury(AiAnalysisResult result) {
        if (result.getIncidentTypes() == null)
            return false;

        boolean isBreakdown = result.getIncidentTypes().stream()
                .anyMatch(t -> "BREAKDOWN".equalsIgnoreCase(t));

        return isBreakdown && !Boolean.TRUE.equals(result.getPossibleInjury());
    }
}
