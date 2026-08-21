package com.example.demo.service.ai;

import com.example.demo.dto.AiAnalysisResult;
import com.example.demo.enums.SeverityLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Post-AI safety rule engine.
 * Validates and overrides AI severity based on operational emergency-priority
 * rules.
 * These are NOT clinical rules — they are operational escalation policies.
 */
@Service
public class SeverityDecisionService {

    private static final Logger log = LoggerFactory.getLogger(SeverityDecisionService.class);

    /**
     * Apply safety rules to AI-determined severity.
     * May escalate severity based on detected conditions.
     *
     * @param result the raw AI analysis result
     * @return the validated/corrected severity level string
     */
    public String validateAndCorrectSeverity(AiAnalysisResult result) {
        SeverityLevel aiSeverity = parseSeverity(result.getSeverity());
        SeverityLevel finalSeverity = aiSeverity;

        // Rule 1: Fire detected → minimum HIGH
        if (Boolean.TRUE.equals(result.getFireDetected())) {
            if (finalSeverity.ordinal() < SeverityLevel.HIGH.ordinal()) {
                log.info("Severity escalated: fire detected → minimum HIGH (was {})", finalSeverity);
                finalSeverity = SeverityLevel.HIGH;
            }
        }

        // Rule 2: Possible injury → cannot remain LOW
        if (Boolean.TRUE.equals(result.getPossibleInjury())) {
            if (finalSeverity == SeverityLevel.LOW) {
                log.info("Severity escalated: possible injury → minimum MEDIUM (was LOW)");
                finalSeverity = SeverityLevel.MEDIUM;
            }
        }

        // Rule 3: Severe vehicle damage + possible injury → minimum HIGH
        if (isSevereDamage(result.getVehicleDamage())
                && Boolean.TRUE.equals(result.getPossibleInjury())) {
            if (finalSeverity.ordinal() < SeverityLevel.HIGH.ordinal()) {
                log.info("Severity escalated: severe damage + possible injury → minimum HIGH (was {})",
                        finalSeverity);
                finalSeverity = SeverityLevel.HIGH;
            }
        }

        // Rule 4: Multiple vehicles + severe damage + fire → CRITICAL
        if (result.getVehicleCount() != null && result.getVehicleCount() >= 2
                && isSevereDamage(result.getVehicleDamage())
                && Boolean.TRUE.equals(result.getFireDetected())) {
            if (finalSeverity != SeverityLevel.CRITICAL) {
                log.info("Severity escalated: multi-vehicle + severe damage + fire → CRITICAL (was {})",
                        finalSeverity);
                finalSeverity = SeverityLevel.CRITICAL;
            }
        }

        return finalSeverity.name();
    }

    /**
     * Validate severity score is within bounds (0-10).
     */
    public double validateSeverityScore(Double score) {
        if (score == null)
            return 5.0;
        return Math.max(0.0, Math.min(10.0, score));
    }

    /**
     * Validate confidence score is within bounds (0-1).
     */
    public double validateConfidenceScore(Double score) {
        if (score == null)
            return 0.5;
        return Math.max(0.0, Math.min(1.0, score));
    }

    private SeverityLevel parseSeverity(String severity) {
        if (severity == null)
            return SeverityLevel.MEDIUM;
        try {
            return SeverityLevel.valueOf(severity.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Unknown severity level from AI: {}, defaulting to MEDIUM", severity);
            return SeverityLevel.MEDIUM;
        }
    }

    private boolean isSevereDamage(String damageLevel) {
        if (damageLevel == null)
            return false;
        return "SEVERE".equalsIgnoreCase(damageLevel);
    }
}
