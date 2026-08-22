package com.example.demo.service.serviceimpl;

import com.example.demo.dto.AiAnalysisResponse;
import com.example.demo.dto.AiAnalysisResult;
import com.example.demo.entity.AiAnalysis;
import com.example.demo.entity.Emergency;
import com.example.demo.entity.Evidence;
import com.example.demo.exception.AiAnalysisException;
import com.example.demo.repository.AiAnalysisRepository;
import com.example.demo.repository.EmergencyRepository;
import com.example.demo.repository.EvidenceRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AiAnalysisService;
import com.example.demo.service.ai.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AiAnalysisServiceImpl implements AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalysisServiceImpl.class);

    private final AiAnalysisRepository aiAnalysisRepository;
    private final EmergencyRepository emergencyRepository;
    private final EvidenceRepository evidenceRepository;
    private final UserRepository userRepository;
    private final AiProviderService aiProviderService;
    private final VideoProcessingService videoProcessingService;
    private final AudioProcessingService audioProcessingService;
    private final SeverityDecisionService severityDecisionService;
    private final EmergencyRecommendationService recommendationService;
    private final ObjectMapper objectMapper;

    public AiAnalysisServiceImpl(
            AiAnalysisRepository aiAnalysisRepository,
            EmergencyRepository emergencyRepository,
            EvidenceRepository evidenceRepository,
            UserRepository userRepository,
            AiProviderService aiProviderService,
            VideoProcessingService videoProcessingService,
            AudioProcessingService audioProcessingService,
            SeverityDecisionService severityDecisionService,
            EmergencyRecommendationService recommendationService,
            ObjectMapper objectMapper) {

        this.aiAnalysisRepository = aiAnalysisRepository;
        this.emergencyRepository = emergencyRepository;
        this.evidenceRepository = evidenceRepository;
        this.userRepository = userRepository;
        this.aiProviderService = aiProviderService;
        this.videoProcessingService = videoProcessingService;
        this.audioProcessingService = audioProcessingService;
        this.severityDecisionService = severityDecisionService;
        this.recommendationService = recommendationService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiAnalysisResponse analyzeEmergency(String userEmail, Long emergencyId) {
        log.info("AI analysis requested for emergency ID: {}", emergencyId);

        // 1. Validate user and emergency ownership
        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Emergency not found with ID: " + emergencyId));

        if (!emergency.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException(
                    "Emergency not found with ID: " + emergencyId);
        }

        // 2. Load evidence
        List<Evidence> evidenceList = evidenceRepository.findByEmergencyId(emergencyId);
        if (evidenceList.isEmpty()) {
            throw new IllegalArgumentException(
                    "No evidence found for emergency ID: " + emergencyId);
        }

        // 3. Create initial PENDING analysis record
        AiAnalysis analysis = AiAnalysis.builder()
                .emergencyId(emergencyId)
                .status("PROCESSING")
                .evidenceCount(evidenceList.size())
                .build();
        analysis = aiAnalysisRepository.save(analysis);

        long startTime = System.currentTimeMillis();
        List<String> warnings = new ArrayList<>();

        try {
            // 4. Categorize evidence by type
            List<String> imageUrls = new ArrayList<>();
            List<String> videoUrls = new ArrayList<>();
            List<String> audioUrls = new ArrayList<>();
            Set<String> modalities = new LinkedHashSet<>();

            for (Evidence ev : evidenceList) {
                String fileType = ev.getFileType() != null ? ev.getFileType().toLowerCase() : "";
                if (fileType.startsWith("image/")) {
                    imageUrls.add(ev.getFileUrl());
                    modalities.add("IMAGE");
                } else if (fileType.startsWith("video/")) {
                    videoUrls.add(ev.getFileUrl());
                    modalities.add("VIDEO");
                } else if (fileType.startsWith("audio/")) {
                    audioUrls.add(ev.getFileUrl());
                    modalities.add("AUDIO");
                } else {
                    warnings.add("Unsupported evidence file type: " + fileType);
                    log.warn("Unsupported evidence type: {} for evidence ID: {}",
                            fileType, ev.getId());
                }
            }

            log.info("Evidence breakdown: images={}, videos={}, audio={}, unsupported={}",
                    imageUrls.size(), videoUrls.size(), audioUrls.size(), warnings.size());

            // 5. Process audio → transcript
            String voiceTranscript = null;
            for (String audioUrl : audioUrls) {
                try {
                    String transcript = audioProcessingService.transcribeFromUrl(audioUrl);
                    if (transcript != null && !transcript.isBlank()) {
                        voiceTranscript = (voiceTranscript == null)
                                ? transcript
                                : voiceTranscript + "\n" + transcript;
                    }
                } catch (Exception e) {
                    warnings.add("Audio transcription failed: " + e.getMessage());
                    log.warn("Audio transcription failed for URL, continuing with other evidence", e);
                }
            }

            // 6. Process videos → frame analyses
            List<AiAnalysisResult> videoFrameAnalyses = new ArrayList<>();
            for (String videoUrl : videoUrls) {
                List<File> frames = null;
                try {
                    frames = videoProcessingService.extractFrames(videoUrl);
                    for (int i = 0; i < frames.size(); i++) {
                        try {
                            // For frame analysis, we need to upload frame or use base64
                            // Using the image URL approach with local file encoding
                            String frameBase64 = encodeFileToBase64(frames.get(i));
                            String dataUrl = "data:image/jpeg;base64," + frameBase64;
                            AiAnalysisResult frameResult = aiProviderService.analyzeImage(
                                    dataUrl,
                                    emergency.getDescription());
                            videoFrameAnalyses.add(frameResult);
                        } catch (Exception e) {
                            warnings.add("Frame " + i + " analysis failed: " + e.getMessage());
                            log.warn("Frame analysis failed", e);
                        }
                    }
                } catch (Exception e) {
                    warnings.add("Video processing failed: " + e.getMessage());
                    log.warn("Video processing failed for URL, continuing", e);
                } finally {
                    if (frames != null) {
                        videoProcessingService.cleanupFrames(frames);
                    }
                }
            }

            // Summarize video frame analyses
            AiAnalysisResult videoSummary = null;
            if (!videoFrameAnalyses.isEmpty()) {
                try {
                    videoSummary = aiProviderService.summarizeFrameAnalyses(
                            videoFrameAnalyses, emergency.getDescription());
                } catch (Exception e) {
                    warnings.add("Video summary failed: " + e.getMessage());
                    log.warn("Video summary generation failed", e);
                }
            }

            // 7. Determine analysis approach: multimodal or single-modality
            AiAnalysisResult finalResult;

            boolean hasImages = !imageUrls.isEmpty();
            boolean hasVideoAnalysis = videoSummary != null || !videoFrameAnalyses.isEmpty();
            boolean hasTranscript = voiceTranscript != null && !voiceTranscript.isBlank();

            int modalityCount = (hasImages ? 1 : 0) + (hasVideoAnalysis ? 1 : 0) + (hasTranscript ? 1 : 0);

            if (modalityCount == 0) {
                throw new AiAnalysisException("No analyzable evidence after processing");
            }

            if (modalityCount > 1) {
                // Multimodal fusion
                List<AiAnalysisResult> frameAnalysesForFusion = videoSummary != null ? List.of(videoSummary)
                        : videoFrameAnalyses;

                finalResult = aiProviderService.analyzeMultimodalEvidence(
                        hasImages ? imageUrls : List.of(),
                        hasVideoAnalysis ? frameAnalysesForFusion : List.of(),
                        voiceTranscript,
                        emergency.getDescription());
            } else if (hasImages) {
                finalResult = aiProviderService.analyzeImages(imageUrls, emergency.getDescription());
            } else if (hasVideoAnalysis) {
                finalResult = videoSummary != null ? videoSummary : videoFrameAnalyses.get(0);
            } else {
                // Transcript only — use multimodal with no images
                finalResult = aiProviderService.analyzeMultimodalEvidence(
                        List.of(), List.of(), voiceTranscript, emergency.getDescription());
            }

            // 8. Apply backend safety rules
            String correctedSeverity = severityDecisionService.validateAndCorrectSeverity(finalResult);
            double validatedSeverityScore = severityDecisionService.validateSeverityScore(
                    finalResult.getSeverityScore());
            double validatedConfidence = severityDecisionService.validateConfidenceScore(
                    finalResult.getConfidenceScore());

            // 9. Determine recommended services
            List<String> recommendedServices = recommendationService.determineServices(
                    finalResult, correctedSeverity);

            // 10. Validate counts
            int vehicleCount = finalResult.getVehicleCount() != null
                    ? Math.max(0, finalResult.getVehicleCount())
                    : 0;
            int personsDetected = finalResult.getPersonsDetected() != null
                    ? Math.max(0, finalResult.getPersonsDetected())
                    : 0;

            // 11. Update analysis entity
            long processingTimeMs = System.currentTimeMillis() - startTime;

            analysis.setIncidentDetected(finalResult.getIncidentDetected());
            analysis.setIncidentTypes(toJsonString(finalResult.getIncidentTypes()));
            analysis.setSeverity(correctedSeverity);
            analysis.setSeverityScore(validatedSeverityScore);
            analysis.setConfidenceScore(validatedConfidence);
            analysis.setVehicleCount(vehicleCount);
            analysis.setPersonsDetected(personsDetected);
            analysis.setVehicleDamage(finalResult.getVehicleDamage());
            analysis.setFireDetected(finalResult.getFireDetected());
            analysis.setSmokeDetected(finalResult.getSmokeDetected());
            analysis.setRoadObstructionDetected(finalResult.getRoadObstructionDetected());
            analysis.setPossibleInjury(finalResult.getPossibleInjury());
            analysis.setHazards(toJsonString(finalResult.getHazards()));
            analysis.setRecommendedServices(toJsonString(recommendedServices));
            analysis.setAiSummary(finalResult.getAiSummary());
            analysis.setRecommendedAction(finalResult.getRecommendedAction());
            analysis.setModelName(finalResult.getModelName());
            analysis.setProcessingTimeMs(processingTimeMs);
            analysis.setVoiceTranscript(voiceTranscript);
            analysis.setModalitiesUsed(String.join(",", modalities));
            analysis.setWarnings(warnings.isEmpty() ? null : String.join("; ", warnings));
            analysis.setStatus("COMPLETED");
            analysis.setAnalyzedAt(LocalDateTime.now());

            analysis = aiAnalysisRepository.save(analysis);

            log.info("AI analysis completed for emergency {}: severity={}, processingTime={}ms",
                    emergencyId, correctedSeverity, processingTimeMs);

            return mapToResponse(analysis);

        } catch (AiAnalysisException | EntityNotFoundException | IllegalArgumentException e) {
            // Update analysis to FAILED
            analysis.setStatus("FAILED");
            analysis.setProcessingTimeMs(System.currentTimeMillis() - startTime);
            analysis.setWarnings(e.getMessage());
            analysis.setAnalyzedAt(LocalDateTime.now());
            aiAnalysisRepository.save(analysis);

            throw e;

        } catch (Exception e) {
            analysis.setStatus("FAILED");
            analysis.setProcessingTimeMs(System.currentTimeMillis() - startTime);
            analysis.setWarnings("Unexpected error: " + e.getMessage());
            analysis.setAnalyzedAt(LocalDateTime.now());
            aiAnalysisRepository.save(analysis);

            log.error("AI analysis failed for emergency {}", emergencyId, e);
            throw new AiAnalysisException("AI analysis failed: " + e.getMessage());
        }
    }

    @Override
    public AiAnalysisResponse getAnalysisByEmergencyId(String userEmail, Long emergencyId) {
        // Validate user and emergency ownership
        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Emergency not found with ID: " + emergencyId));

        if (!emergency.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException(
                    "Emergency not found with ID: " + emergencyId);
        }

        AiAnalysis analysis = aiAnalysisRepository
                .findTopByEmergencyIdOrderByAnalyzedAtDesc(emergencyId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No AI analysis found for emergency ID: " + emergencyId));

        return mapToResponse(analysis);
    }

    // ========== Helper Methods ==========

    private AiAnalysisResponse mapToResponse(AiAnalysis analysis) {
        return AiAnalysisResponse.builder()
                .analysisId(analysis.getId())
                .emergencyId(analysis.getEmergencyId())
                .incidentDetected(analysis.getIncidentDetected())
                .incidentTypes(fromJsonList(analysis.getIncidentTypes()))
                .severity(analysis.getSeverity())
                .severityScore(analysis.getSeverityScore())
                .confidenceScore(analysis.getConfidenceScore())
                .vehicleCount(analysis.getVehicleCount())
                .personsDetected(analysis.getPersonsDetected())
                .vehicleDamage(analysis.getVehicleDamage())
                .fireDetected(analysis.getFireDetected())
                .smokeDetected(analysis.getSmokeDetected())
                .roadObstructionDetected(analysis.getRoadObstructionDetected())
                .possibleInjury(analysis.getPossibleInjury())
                .hazards(fromJsonList(analysis.getHazards()))
                .recommendedServices(fromJsonList(analysis.getRecommendedServices()))
                .aiSummary(analysis.getAiSummary())
                .recommendedAction(analysis.getRecommendedAction())
                .status(analysis.getStatus())
                .modelName(analysis.getModelName())
                .processingTimeMs(analysis.getProcessingTimeMs())
                .analyzedAt(analysis.getAnalyzedAt())
                .warnings(analysis.getWarnings() != null
                        ? Arrays.asList(analysis.getWarnings().split("; "))
                        : null)
                .build();
    }

    private String toJsonString(List<String> list) {
        if (list == null || list.isEmpty())
            return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            return String.join(",", list);
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> fromJsonList(String json) {
        if (json == null || json.isBlank())
            return List.of();
        try {
            return objectMapper.readValue(json, List.class);
        } catch (JsonProcessingException e) {
            return Arrays.asList(json.split(","));
        }
    }

    private String encodeFileToBase64(File file) {
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(file.toPath());
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            throw new AiAnalysisException("Failed to encode file to base64: " + e.getMessage());
        }
    }
}
