package com.example.demo;

import com.example.demo.dto.AiAnalysisResult;
import com.example.demo.entity.AiAnalysis;
import com.example.demo.entity.Emergency;
import com.example.demo.entity.Evidence;
import com.example.demo.entity.User;
import com.example.demo.entity.Vehicle;
import com.example.demo.exception.AiAnalysisException;
import com.example.demo.repository.AiAnalysisRepository;
import com.example.demo.repository.EmergencyRepository;
import com.example.demo.repository.EvidenceRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.VehicleRepository;
import com.example.demo.service.ai.AiProviderService;
import com.example.demo.service.ai.EmergencyRecommendationService;
import com.example.demo.service.ai.SeverityDecisionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.MediaType;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive AI Analysis Module tests.
 * All OpenAI calls are mocked — no API credits consumed.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class AiAnalysisModuleTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private VehicleRepository vehicleRepository;

        @Autowired
        private EmergencyRepository emergencyRepository;

        @Autowired
        private EvidenceRepository evidenceRepository;

        @Autowired
        private AiAnalysisRepository aiAnalysisRepository;

        @MockitoBean
        private AiProviderService aiProviderService;

        @Autowired
        private SeverityDecisionService severityDecisionService;

        @Autowired
        private EmergencyRecommendationService recommendationService;

        private String jwtToken;
        private Long emergencyId;
        private Long userId;

        @BeforeEach
        void setUp() throws Exception {
                // Create a fresh user, vehicle, emergency, and evidence for each test
                String email = "aitest" + System.currentTimeMillis() + "@example.com";
                String phone = "90" + (System.currentTimeMillis() % 100000000);

                // Register user to get JWT
                Map<String, String> regRequest = new HashMap<>();
                regRequest.put("fullName", "AI Test User");
                regRequest.put("email", email);
                regRequest.put("phone", phone);
                regRequest.put("password", "Password123!");

                MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(regRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                Map<?, ?> regResp = objectMapper.readValue(
                                regResult.getResponse().getContentAsString(), Map.class);
                jwtToken = (String) regResp.get("token");

                // Register vehicle
                Map<String, Object> vehicleReq = new HashMap<>();
                vehicleReq.put("vehicleNumber", "AI" + (System.nanoTime() % 100000000L));
                vehicleReq.put("vehicleType", "CAR");

                MvcResult vehicleResult = mockMvc.perform(post("/api/vehicles")
                                .header("Authorization", "Bearer " + jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(vehicleReq)))
                                .andExpect(status().isCreated())
                                .andReturn();

                Map<?, ?> vehicleResp = objectMapper.readValue(
                                vehicleResult.getResponse().getContentAsString(), Map.class);
                Long vehicleId = ((Number) vehicleResp.get("id")).longValue();

                // Create emergency
                Map<String, Object> emergencyReq = new HashMap<>();
                emergencyReq.put("vehicleId", vehicleId);
                emergencyReq.put("emergencyType", "ACCIDENT");
                emergencyReq.put("description", "Two-car collision on highway");
                emergencyReq.put("latitude", 12.9716);
                emergencyReq.put("longitude", 77.5946);

                MvcResult emergencyResult = mockMvc.perform(post("/api/emergencies")
                                .header("Authorization", "Bearer " + jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(emergencyReq)))
                                .andExpect(status().isCreated())
                                .andReturn();

                Map<?, ?> emergencyResp = objectMapper.readValue(
                                emergencyResult.getResponse().getContentAsString(), Map.class);
                emergencyId = ((Number) emergencyResp.get("id")).longValue();
                userId = ((Number) emergencyResp.get("userId")).longValue();
        }

        private void addImageEvidence() {
                Evidence evidence = Evidence.builder()
                                .emergencyId(emergencyId)
                                .uploadedBy(userId)
                                .fileUrl("https://res.cloudinary.com/test/image/upload/v1/test_accident.jpg")
                                .publicId("test_accident")
                                .fileType("image/jpeg")
                                .build();
                evidenceRepository.save(evidence);
        }

        private void addVideoEvidence() {
                Evidence evidence = Evidence.builder()
                                .emergencyId(emergencyId)
                                .uploadedBy(userId)
                                .fileUrl("https://res.cloudinary.com/test/video/upload/v1/test_video.mp4")
                                .publicId("test_video")
                                .fileType("video/mp4")
                                .build();
                evidenceRepository.save(evidence);
        }

        private void addAudioEvidence() {
                Evidence evidence = Evidence.builder()
                                .emergencyId(emergencyId)
                                .uploadedBy(userId)
                                .fileUrl("https://res.cloudinary.com/test/video/upload/v1/test_audio.mp3")
                                .publicId("test_audio")
                                .fileType("audio/mpeg")
                                .build();
                evidenceRepository.save(evidence);
        }

        private AiAnalysisResult buildMockResult() {
                return AiAnalysisResult.builder()
                                .incidentDetected(true)
                                .incidentTypes(List.of("ACCIDENT"))
                                .severity("HIGH")
                                .severityScore(7.5)
                                .confidenceScore(0.91)
                                .vehicleCount(2)
                                .personsDetected(2)
                                .vehicleDamage("SEVERE")
                                .fireDetected(false)
                                .smokeDetected(false)
                                .roadObstructionDetected(true)
                                .possibleInjury(true)
                                .hazards(List.of("DEBRIS", "ROAD_OBSTRUCTION"))
                                .aiSummary("Two vehicles involved in severe collision with road debris.")
                                .recommendedServices(List.of("AMBULANCE", "POLICE"))
                                .recommendedAction("Urgent emergency response recommended.")
                                .modelName("gpt-4o")
                                .processingTimeMs(3200L)
                                .build();
        }

        // ==================== TEST 1: Image analysis success ====================

        @Test
        @DisplayName("AI 1: Single image analysis success")
        void testImageAnalysisSuccess() throws Exception {
                addImageEvidence();

                when(aiProviderService.analyzeImages(anyList(), anyString()))
                                .thenReturn(buildMockResult());

                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.analysisId").exists())
                                .andExpect(jsonPath("$.emergencyId").value(emergencyId))
                                .andExpect(jsonPath("$.incidentDetected").value(true))
                                .andExpect(jsonPath("$.severity").value("HIGH"))
                                .andExpect(jsonPath("$.status").value("COMPLETED"))
                                .andExpect(jsonPath("$.vehicleCount").value(2))
                                .andExpect(jsonPath("$.personsDetected").value(2));

                verify(aiProviderService).analyzeImages(anyList(), anyString());
        }

        // ==================== TEST 2: Multiple image analysis ====================

        @Test
        @DisplayName("AI 2: Multiple image analysis")
        void testMultipleImageAnalysis() throws Exception {
                addImageEvidence();
                // Add second image
                Evidence evidence2 = Evidence.builder()
                                .emergencyId(emergencyId)
                                .uploadedBy(userId)
                                .fileUrl("https://res.cloudinary.com/test/image/upload/v1/test_accident2.jpg")
                                .publicId("test_accident2")
                                .fileType("image/jpeg")
                                .build();
                evidenceRepository.save(evidence2);

                when(aiProviderService.analyzeImages(anyList(), anyString()))
                                .thenReturn(buildMockResult());

                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.status").value("COMPLETED"));

                verify(aiProviderService).analyzeImages(argThat(list -> list.size() == 2), anyString());
        }

        // ==================== TEST 3: Emergency not found ====================

        @Test
        @DisplayName("AI 3: Emergency not found")
        void testEmergencyNotFound() throws Exception {
                mockMvc.perform(post("/api/ai-analysis/emergency/9999999")
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isNotFound());
        }

        // ==================== TEST 4: Unauthorized emergency ====================

        @Test
        @DisplayName("AI 4: Unauthorized emergency access")
        void testUnauthorizedEmergencyAccess() throws Exception {
                // Register another user
                Map<String, String> regRequest2 = new HashMap<>();
                regRequest2.put("fullName", "Other User");
                regRequest2.put("email", "other" + System.currentTimeMillis() + "@example.com");
                regRequest2.put("phone", "81" + (System.currentTimeMillis() % 100000000));
                regRequest2.put("password", "Password123!");

                MvcResult regResult2 = mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(regRequest2)))
                                .andExpect(status().isCreated())
                                .andReturn();

                Map<?, ?> regResp2 = objectMapper.readValue(
                                regResult2.getResponse().getContentAsString(), Map.class);
                String otherToken = (String) regResp2.get("token");

                addImageEvidence();

                // Other user tries to analyze this emergency
                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + otherToken))
                                .andExpect(status().isNotFound());
        }

        // ==================== TEST 5: No evidence ====================

        @Test
        @DisplayName("AI 5: No evidence for emergency")
        void testNoEvidence() throws Exception {
                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isBadRequest());
        }

        // ==================== TEST 6: AI timeout/failure ====================

        @Test
        @DisplayName("AI 6: AI provider timeout")
        void testAiTimeout() throws Exception {
                addImageEvidence();

                when(aiProviderService.analyzeImages(anyList(), anyString()))
                                .thenThrow(new AiAnalysisException("OpenAI API call failed: timeout"));

                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isServiceUnavailable());

                // Verify analysis was saved as FAILED
                List<AiAnalysis> analyses = aiAnalysisRepository.findByEmergencyId(emergencyId);
                assertFalse(analyses.isEmpty());
                assertEquals("FAILED", analyses.get(analyses.size() - 1).getStatus());
        }

        // ==================== TEST 7: AI malformed JSON ====================

        @Test
        @DisplayName("AI 7: AI returns malformed response")
        void testAiMalformedResponse() throws Exception {
                addImageEvidence();

                when(aiProviderService.analyzeImages(anyList(), anyString()))
                                .thenThrow(new AiAnalysisException("Failed to parse AI response"));

                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isServiceUnavailable());
        }

        // ==================== TEST 8: Fire severity escalation ====================

        @Test
        @DisplayName("AI 8: Fire detection escalates severity to HIGH")
        void testFireSeverityEscalation() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .severity("LOW")
                                .fireDetected(true)
                                .possibleInjury(false)
                                .vehicleDamage("MINOR")
                                .vehicleCount(1)
                                .build();

                String corrected = severityDecisionService.validateAndCorrectSeverity(result);
                assertEquals("HIGH", corrected);
        }

        // ==================== TEST 9: Possible injury ambulance recommendation
        // ====================

        @Test
        @DisplayName("AI 9: Possible injury triggers AMBULANCE recommendation")
        void testInjuryAmbulanceRecommendation() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .incidentTypes(List.of("ACCIDENT"))
                                .severity("MEDIUM")
                                .possibleInjury(true)
                                .fireDetected(false)
                                .roadObstructionDetected(false)
                                .vehicleDamage("MODERATE")
                                .recommendedServices(List.of())
                                .build();

                List<String> services = recommendationService.determineServices(result, "MEDIUM");
                assertTrue(services.contains("AMBULANCE"));
        }

        // ==================== TEST 10: Critical mandatory services
        // ====================

        @Test
        @DisplayName("AI 10: Critical severity triggers AMBULANCE + POLICE")
        void testCriticalMandatoryServices() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .incidentTypes(List.of("ACCIDENT"))
                                .severity("CRITICAL")
                                .possibleInjury(true)
                                .fireDetected(true)
                                .roadObstructionDetected(false)
                                .vehicleDamage("SEVERE")
                                .recommendedServices(List.of())
                                .build();

                List<String> services = recommendationService.determineServices(result, "CRITICAL");
                assertTrue(services.contains("AMBULANCE"));
                assertTrue(services.contains("POLICE"));
                assertTrue(services.contains("FIRE_RESCUE"));
                assertTrue(services.contains("HOSPITAL"));
        }

        // ==================== TEST 11: Road obstruction rule ====================

        @Test
        @DisplayName("AI 11: Road obstruction triggers POLICE + ROADSIDE_ASSISTANCE")
        void testRoadObstructionRule() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .incidentTypes(List.of("ROAD_HAZARD"))
                                .severity("MEDIUM")
                                .possibleInjury(false)
                                .fireDetected(false)
                                .roadObstructionDetected(true)
                                .vehicleDamage("NONE")
                                .recommendedServices(List.of())
                                .build();

                List<String> services = recommendationService.determineServices(result, "MEDIUM");
                assertTrue(services.contains("POLICE"));
                assertTrue(services.contains("ROADSIDE_ASSISTANCE"));
        }

        // ==================== TEST 12: Severity score validation ====================

        @Test
        @DisplayName("AI 12: Invalid severity score clamped to valid range")
        void testInvalidSeverityScore() {
                assertEquals(10.0, severityDecisionService.validateSeverityScore(15.0));
                assertEquals(0.0, severityDecisionService.validateSeverityScore(-5.0));
                assertEquals(5.0, severityDecisionService.validateSeverityScore(null));
                assertEquals(7.5, severityDecisionService.validateSeverityScore(7.5));
        }

        // ==================== TEST 13: Confidence score validation
        // ====================

        @Test
        @DisplayName("AI 13: Invalid confidence score clamped to valid range")
        void testInvalidConfidenceScore() {
                assertEquals(1.0, severityDecisionService.validateConfidenceScore(1.5));
                assertEquals(0.0, severityDecisionService.validateConfidenceScore(-0.5));
                assertEquals(0.5, severityDecisionService.validateConfidenceScore(null));
                assertEquals(0.85, severityDecisionService.validateConfidenceScore(0.85));
        }

        // ==================== TEST 14: Possible injury cannot be LOW
        // ====================

        @Test
        @DisplayName("AI 14: Possible injury escalates LOW to MEDIUM")
        void testInjuryCannotBeLow() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .severity("LOW")
                                .possibleInjury(true)
                                .fireDetected(false)
                                .vehicleDamage("MINOR")
                                .vehicleCount(1)
                                .build();

                String corrected = severityDecisionService.validateAndCorrectSeverity(result);
                assertEquals("MEDIUM", corrected);
        }

        // ==================== TEST 15: Multi-vehicle + fire + severe → CRITICAL
        // ====================

        @Test
        @DisplayName("AI 15: Multi-vehicle + severe damage + fire escalates to CRITICAL")
        void testMultiVehicleFireCritical() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .severity("MEDIUM")
                                .fireDetected(true)
                                .possibleInjury(true)
                                .vehicleDamage("SEVERE")
                                .vehicleCount(3)
                                .build();

                String corrected = severityDecisionService.validateAndCorrectSeverity(result);
                assertEquals("CRITICAL", corrected);
        }

        // ==================== TEST 16: AI result saved correctly ====================

        @Test
        @DisplayName("AI 16: Analysis result saved correctly in database")
        void testResultSavedCorrectly() throws Exception {
                addImageEvidence();

                when(aiProviderService.analyzeImages(anyList(), anyString()))
                                .thenReturn(buildMockResult());

                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isCreated());

                Optional<AiAnalysis> saved = aiAnalysisRepository
                                .findTopByEmergencyIdOrderByAnalyzedAtDesc(emergencyId);

                assertTrue(saved.isPresent());
                assertEquals("COMPLETED", saved.get().getStatus());
                assertEquals(emergencyId, saved.get().getEmergencyId());
                assertNotNull(saved.get().getAnalyzedAt());
                assertNotNull(saved.get().getProcessingTimeMs());
        }

        // ==================== TEST 17: GET saved analysis ====================

        @Test
        @DisplayName("AI 17: GET returns saved analysis result")
        void testGetSavedAnalysis() throws Exception {
                addImageEvidence();

                when(aiProviderService.analyzeImages(anyList(), anyString()))
                                .thenReturn(buildMockResult());

                // First, run the analysis
                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isCreated());

                // Then, get the result
                mockMvc.perform(get("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.emergencyId").value(emergencyId))
                                .andExpect(jsonPath("$.status").value("COMPLETED"))
                                .andExpect(jsonPath("$.incidentDetected").value(true));
        }

        // ==================== TEST 18: Failed analysis status ====================

        @Test
        @DisplayName("AI 18: Failed analysis has FAILED status")
        void testFailedAnalysisStatus() throws Exception {
                addImageEvidence();

                when(aiProviderService.analyzeImages(anyList(), anyString()))
                                .thenThrow(new AiAnalysisException("OpenAI unavailable"));

                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isServiceUnavailable());

                List<AiAnalysis> analyses = aiAnalysisRepository.findByEmergencyId(emergencyId);
                assertFalse(analyses.isEmpty());
                AiAnalysis failedAnalysis = analyses.get(analyses.size() - 1);
                assertEquals("FAILED", failedAnalysis.getStatus());
                assertNotNull(failedAnalysis.getWarnings());
        }

        // ==================== TEST 19: No analysis found for GET ====================

        @Test
        @DisplayName("AI 19: GET returns 404 when no analysis exists")
        void testGetNoAnalysisFound() throws Exception {
                mockMvc.perform(get("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isNotFound());
        }

        // ==================== TEST 20: Unsupported evidence type ====================

        @Test
        @DisplayName("AI 20: Unsupported evidence type generates warning")
        void testUnsupportedEvidenceType() throws Exception {
                // Add evidence with unsupported type
                Evidence evidence = Evidence.builder()
                                .emergencyId(emergencyId)
                                .uploadedBy(userId)
                                .fileUrl("https://res.cloudinary.com/test/raw/upload/v1/test.pdf")
                                .publicId("test_pdf")
                                .fileType("application/pdf")
                                .build();
                evidenceRepository.save(evidence);

                // Also add valid image so analysis doesn't completely fail
                addImageEvidence();

                when(aiProviderService.analyzeImages(anyList(), anyString()))
                                .thenReturn(buildMockResult());

                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId)
                                .header("Authorization", "Bearer " + jwtToken))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.warnings").isArray())
                                .andExpect(jsonPath("$.status").value("COMPLETED"));
        }

        // ==================== TEST 21: Breakdown + no injury → ROADSIDE_ASSISTANCE
        // ====================

        @Test
        @DisplayName("AI 21: Breakdown without injury recommends ROADSIDE_ASSISTANCE")
        void testBreakdownRoadsideAssistance() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .incidentTypes(List.of("BREAKDOWN"))
                                .severity("LOW")
                                .possibleInjury(false)
                                .fireDetected(false)
                                .roadObstructionDetected(false)
                                .vehicleDamage("NONE")
                                .recommendedServices(List.of())
                                .build();

                List<String> services = recommendationService.determineServices(result, "LOW");
                assertTrue(services.contains("ROADSIDE_ASSISTANCE"));
        }

        // ==================== TEST 22: Severe damage + injury → HIGH
        // ====================

        @Test
        @DisplayName("AI 22: Severe damage + possible injury → minimum HIGH severity")
        void testSevereDamageInjuryEscalation() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .severity("MEDIUM")
                                .possibleInjury(true)
                                .fireDetected(false)
                                .vehicleDamage("SEVERE")
                                .vehicleCount(1)
                                .build();

                String corrected = severityDecisionService.validateAndCorrectSeverity(result);
                assertEquals("HIGH", corrected);
        }

        // ==================== TEST 23: No token → forbidden ====================

        @Test
        @DisplayName("AI 23: Request without JWT token returns 403")
        void testNoTokenForbidden() throws Exception {
                mockMvc.perform(post("/api/ai-analysis/emergency/" + emergencyId))
                                .andExpect(status().isForbidden());
        }

        // ==================== TEST 24: Severe collision → POLICE ====================

        @Test
        @DisplayName("AI 24: Severe collision recommends POLICE")
        void testSevereCollisionPolice() {
                AiAnalysisResult result = AiAnalysisResult.builder()
                                .incidentTypes(List.of("ACCIDENT"))
                                .severity("HIGH")
                                .possibleInjury(false)
                                .fireDetected(false)
                                .roadObstructionDetected(false)
                                .vehicleDamage("SEVERE")
                                .recommendedServices(List.of())
                                .build();

                List<String> services = recommendationService.determineServices(result, "HIGH");
                assertTrue(services.contains("POLICE"));
        }
}
