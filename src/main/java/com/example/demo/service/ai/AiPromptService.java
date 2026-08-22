package com.example.demo.service.ai;

import org.springframework.stereotype.Service;

/**
 * Centralized prompt management for road-emergency AI analysis.
 * All prompt text is defined here — never scattered across classes.
 */
@Service
public class AiPromptService {

    private static final String SYSTEM_PROMPT = "You are an emergency road-scene analysis assistant.\n\n" +
            "RULES:\n" +
            "- Analyze ONLY the provided evidence. Do NOT invent facts.\n" +
            "- Do NOT diagnose medical conditions (no internal bleeding, fractures, etc.).\n" +
            "- You MAY state: possible injury, possible occupant risk, person appears motionless.\n" +
            "- Separate visually observed evidence from reporter-provided information.\n" +
            "- Return ONLY valid JSON — no markdown, no explanation, no extra text.\n\n" +
            "IDENTIFY:\n" +
            "- Incident type(s): ACCIDENT, FIRE, BREAKDOWN, ROAD_HAZARD, MEDICAL_EMERGENCY, OTHER\n" +
            "- Severity: LOW, MEDIUM, HIGH, CRITICAL\n" +
            "- Visible damage level: NONE, MINOR, MODERATE, SEVERE\n" +
            "- Fire, smoke, debris, road obstruction presence\n" +
            "- Vehicle count, persons detected\n" +
            "- Possible occupant risk or injury indicators\n" +
            "- Hazards: FIRE, SMOKE, DEBRIS, ROAD_OBSTRUCTION, FUEL_SPILL, OTHER\n" +
            "- Recommended emergency services: POLICE, AMBULANCE, HOSPITAL, FIRE_RESCUE, ROADSIDE_ASSISTANCE\n" +
            "- Confidence score (0.0 to 1.0)\n" +
            "- Severity score (0.0 to 10.0)\n" +
            "- Short evidence-grounded summary\n\n" +
            "If evidence is insufficient, lower confidence and explicitly state uncertainty.\n\n" +
            "REQUIRED JSON FORMAT:\n" +
            "{\n" +
            "  \"incidentDetected\": true/false,\n" +
            "  \"incidentTypes\": [\"ACCIDENT\"],\n" +
            "  \"severity\": \"HIGH\",\n" +
            "  \"severityScore\": 7.5,\n" +
            "  \"confidenceScore\": 0.85,\n" +
            "  \"vehicleCount\": 2,\n" +
            "  \"personsDetected\": 1,\n" +
            "  \"vehicleDamage\": \"SEVERE\",\n" +
            "  \"fireDetected\": false,\n" +
            "  \"smokeDetected\": false,\n" +
            "  \"roadObstructionDetected\": true,\n" +
            "  \"possibleInjury\": true,\n" +
            "  \"hazards\": [\"DEBRIS\", \"ROAD_OBSTRUCTION\"],\n" +
            "  \"aiSummary\": \"...\",\n" +
            "  \"recommendedServices\": [\"AMBULANCE\", \"POLICE\"],\n" +
            "  \"recommendedAction\": \"...\"\n" +
            "}";

    public String getSystemPrompt() {
        return SYSTEM_PROMPT;
    }

    public String buildImageAnalysisPrompt(String emergencyContext) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analyze the following road-emergency image(s) for incident assessment.");
        if (emergencyContext != null && !emergencyContext.isBlank()) {
            sb.append("\n\nReporter-provided context: ").append(emergencyContext);
        }
        sb.append("\n\nReturn valid JSON only.");
        return sb.toString();
    }

    public String buildVideoFramePrompt(int frameIndex, int totalFrames, String emergencyContext) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analyze this video frame (").append(frameIndex + 1)
                .append(" of ").append(totalFrames)
                .append(") from a road-emergency video.");
        if (emergencyContext != null && !emergencyContext.isBlank()) {
            sb.append("\n\nReporter-provided context: ").append(emergencyContext);
        }
        sb.append("\n\nReturn valid JSON only.");
        return sb.toString();
    }

    public String buildMultimodalPrompt(
            boolean hasImages, boolean hasVideoAnalysis,
            String voiceTranscript, String emergencyContext) {

        StringBuilder sb = new StringBuilder();
        sb.append("Provide a comprehensive multimodal emergency assessment combining all available evidence:");

        if (hasImages) {
            sb.append("\n- Image evidence is provided below.");
        }
        if (hasVideoAnalysis) {
            sb.append("\n- Video frame analysis results are provided below.");
        }
        if (voiceTranscript != null && !voiceTranscript.isBlank()) {
            sb.append("\n- Voice transcript from reporter: \"").append(voiceTranscript).append("\"");
            sb.append("\n  NOTE: This is reporter-provided context, NOT AI-verified medical assessment.");
        }
        if (emergencyContext != null && !emergencyContext.isBlank()) {
            sb.append("\n- Reporter-provided emergency context: ").append(emergencyContext);
        }

        sb.append("\n\nReturn valid JSON only.");
        return sb.toString();
    }

    public String buildFrameSummaryPrompt(int frameCount) {
        return "Summarize the following " + frameCount +
                " individual video frame analyses into a single comprehensive video-level assessment." +
                "\n\nReturn valid JSON only.";
    }
}
