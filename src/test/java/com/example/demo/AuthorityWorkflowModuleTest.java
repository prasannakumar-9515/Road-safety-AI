package com.example.demo;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.provider.PushNotificationProvider;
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

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
public class AuthorityWorkflowModuleTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private AuthorityRepository authorityRepository;

        @Autowired
        private EmergencyRepository emergencyRepository;

        @Autowired
        private IncidentAuthorityRepository incidentAuthorityRepository;

        @Autowired
        private RescueResponseRepository rescueResponseRepository;

        @Autowired
        private AiAnalysisRepository aiAnalysisRepository;

        @Autowired
        private NotificationRepository notificationRepository;

        @Autowired
        private DeviceTokenRepository deviceTokenRepository;

        @Autowired
        private VehicleRepository vehicleRepository;

        @Autowired
        private AuditLogRepository auditLogRepository;

        @MockitoBean
        private PushNotificationProvider pushNotificationProvider;

        private String policeJwt;
        private String userJwt;

        private User regularUser;

        private Authority policeAuth;
        private Authority ambulanceAuth;

        private Emergency testEmergency;
        private IncidentAuthority incidentAuthPolice;

        @BeforeEach
        void setUp() throws Exception {
                // Cleanup repositories in dependency order
                rescueResponseRepository.deleteAll();
                incidentAuthorityRepository.deleteAll();
                notificationRepository.deleteAll();
                aiAnalysisRepository.deleteAll();
                deviceTokenRepository.deleteAll();
                emergencyRepository.deleteAll();
                vehicleRepository.deleteAll();
                authorityRepository.deleteAll();
                auditLogRepository.deleteAll();
                userRepository.deleteAll();

                // 1. Create Police Authority
                registerUser("Police Force", "police@example.com", "9999888877", "AUTHORITY");
                policeJwt = loginUser("police@example.com");
                policeAuth = authorityRepository.save(Authority.builder()
                                .name("Police HQ")
                                .authorityType("POLICE")
                                .email("police@example.com")
                                .latitude(12.9716)
                                .longitude(77.5946)
                                .active(true)
                                .build());

                // 2. Create Ambulance Authority
                registerUser("Medical Center", "ambulance@example.com", "7777888899", "AUTHORITY");
                loginUser("ambulance@example.com");
                ambulanceAuth = authorityRepository.save(Authority.builder()
                                .name("Ambulance HQ")
                                .authorityType("AMBULANCE")
                                .email("ambulance@example.com")
                                .latitude(12.9720)
                                .longitude(77.5950)
                                .active(true)
                                .build());

                // 3. Create Regular User
                registerUser("Reporter Bob", "bob@example.com", "1111222233", "VEHICLE_OWNER");
                userJwt = loginUser("bob@example.com");
                regularUser = userRepository.findByEmail("bob@example.com").orElseThrow();

                // Register Bob's device token for push notifications
                deviceTokenRepository.save(DeviceToken.builder()
                                .user(regularUser)
                                .token("bob-token")
                                .platform("ANDROID")
                                .active(true)
                                .build());

                // Register a vehicle for Bob
                Vehicle bobVehicle = vehicleRepository.save(Vehicle.builder()
                                .owner(regularUser)
                                .vehicleNumber("KA03H1234")
                                .vehicleType("CAR")
                                .build());

                // Create a test emergency reported by Bob
                testEmergency = emergencyRepository.save(Emergency.builder()
                                .user(regularUser)
                                .vehicle(bobVehicle)
                                .emergencyType("COLLISION")
                                .latitude(12.9715)
                                .longitude(77.5945)
                                .formattedAddress("MG Road, Bangalore")
                                .status("CREATED")
                                .build());

                // Create AI analysis for the emergency
                aiAnalysisRepository.save(AiAnalysis.builder()
                                .emergencyId(testEmergency.getId())
                                .severity("HIGH")
                                .recommendedServices("[\"POLICE\", \"AMBULANCE\"]")
                                .aiSummary("Accident with minor injuries")
                                .analyzedAt(LocalDateTime.now())
                                .build());

                // Assign emergency to initial Notified Authorities
                incidentAuthPolice = incidentAuthorityRepository.save(IncidentAuthority.builder()
                                .emergency(testEmergency)
                                .authority(policeAuth)
                                .responseStatus("NOTIFIED")
                                .createdAt(LocalDateTime.now())
                                .build());

                incidentAuthorityRepository.save(IncidentAuthority.builder()
                                .emergency(testEmergency)
                                .authority(ambulanceAuth)
                                .responseStatus("NOTIFIED")
                                .createdAt(LocalDateTime.now())
                                .build());

                // Mock FCM push provider to return success
                when(pushNotificationProvider.send(anyString(), anyString(), anyString(), anyMap()))
                                .thenReturn(PushSendResult.builder().success(true).providerMessageId("mock-msg-id")
                                                .build());
        }

        private void registerUser(String name, String email, String phone, String role) throws Exception {
                Map<String, String> request = new HashMap<>();
                request.put("fullName", name);
                request.put("email", email);
                request.put("phone", phone);
                request.put("role", role);
                request.put("password", "Password123!");

                mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated());
        }

        private String loginUser(String email) throws Exception {
                Map<String, String> request = new HashMap<>();
                request.put("email", email);
                request.put("password", "Password123!");

                MvcResult result = mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andReturn();

                Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
                return "Bearer " + resp.get("token").toString();
        }

        // ==========================================
        // GET INBOX ENPOINTS (5 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("1. Get Inbox - Returns emergency summaries assigned to the authority")
        void getInbox_validAuthority_shouldReturnSummaries() throws Exception {
                mockMvc.perform(get("/api/authority/inbox")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].emergencyId").value(testEmergency.getId()))
                                .andExpect(jsonPath("$[0].responseStatus").value("NOTIFIED"))
                                .andExpect(jsonPath("$[0].severity").value("HIGH"));
        }

        @Test
        @DisplayName("2. Get Inbox - Returns empty list when no emergency assigned")
        void getInbox_noAssignedEmergencies_shouldReturnEmptyList() throws Exception {
                incidentAuthorityRepository.deleteAll();

                mockMvc.perform(get("/api/authority/inbox")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("3. Get Inbox - Forbidden for non-authority users")
        void getInbox_regularUser_shouldReturnForbidden() throws Exception {
                mockMvc.perform(get("/api/authority/inbox")
                                .header("Authorization", userJwt))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("4. Get Inbox - Invalid/Non-existent auth user token should fail")
        void getInbox_invalidAuthUser_shouldFail() throws Exception {
                // Register an authority with no authority profile record
                registerUser("Fake Auth", "fake@example.com", "5555444433", "AUTHORITY");
                String fakeJwt = loginUser("fake@example.com");

                mockMvc.perform(get("/api/authority/inbox")
                                .header("Authorization", fakeJwt))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("5. Get Inbox - Unauthenticated request fails with forbidden or unauthorized")
        void getInbox_unauthenticated_shouldReturnForbidden() throws Exception {
                mockMvc.perform(get("/api/authority/inbox"))
                                .andExpect(status().isForbidden());
        }

        // ==========================================
        // GET DETAIL ENPOINTS (5 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("6. Get Detail - Returns comprehensive details for assigned emergency")
        void getDetail_validAssigned_shouldReturnDetails() throws Exception {
                mockMvc.perform(get("/api/authority/emergencies/" + testEmergency.getId())
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.emergencyId").value(testEmergency.getId()))
                                .andExpect(jsonPath("$.reporterName").value("Reporter Bob"))
                                .andExpect(jsonPath("$.aiSummary").value("Accident with minor injuries"))
                                .andExpect(jsonPath("$.recommendedServices.length()").value(2));
        }

        @Test
        @DisplayName("7. Get Detail - Returns 400 when emergency is not assigned to authority")
        void getDetail_notAssigned_shouldReturnBadRequest() throws Exception {
                // Delete assignment
                incidentAuthorityRepository.delete(incidentAuthPolice);

                mockMvc.perform(get("/api/authority/emergencies/" + testEmergency.getId())
                                .header("Authorization", policeJwt))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("8. Get Detail - Forbidden for non-authority users")
        void getDetail_regularUser_shouldReturnForbidden() throws Exception {
                mockMvc.perform(get("/api/authority/emergencies/" + testEmergency.getId())
                                .header("Authorization", userJwt))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("9. Get Detail - Unauthenticated request returns Forbidden")
        void getDetail_unauthenticated_shouldFail() throws Exception {
                mockMvc.perform(get("/api/authority/emergencies/" + testEmergency.getId()))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("10. Get Detail - Recommended services lists parsed correctly from AI JSON")
        void getDetail_recommendedServicesParsing_shouldWork() throws Exception {
                mockMvc.perform(get("/api/authority/emergencies/" + testEmergency.getId())
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.recommendedServices[0]").value("POLICE"))
                                .andExpect(jsonPath("$.recommendedServices[1]").value("AMBULANCE"));
        }

        // ==========================================
        // ACCEPT EMERGENCY (7 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("11. Accept - Updates IncidentAuthority & creates RescueResponse")
        void accept_validPending_shouldSucceed() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("ACCEPTED"));

                // Verify database updates
                IncidentAuthority ia = incidentAuthorityRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();
                assertEquals("ACCEPTED", ia.getResponseStatus());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();
                assertEquals("ACCEPTED", rr.getStatus());
                assertNotNull(rr.getAcceptedAt());

                // Verify emergency state updated to ACCEPTED
                Emergency em = emergencyRepository.findById(testEmergency.getId()).orElseThrow();
                assertEquals("ACCEPTED", em.getStatus());
        }

        @Test
        @DisplayName("12. Accept - Idempotent accept transitions correctly")
        void accept_idempotentAccept_shouldMaintainAcceptedState() throws Exception {
                // Initial accept
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                // Repeated accept
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("13. Accept - Reject state transition fails acceptance")
        void accept_fromRejectedState_shouldFail() throws Exception {
                // Set to REJECTED
                incidentAuthPolice.setResponseStatus("REJECTED");
                incidentAuthorityRepository.save(incidentAuthPolice);

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isBadRequest()); // Validation check throws
                                                                     // IllegalArgumentException
        }

        @Test
        @DisplayName("14. Accept - Verify invalid status validation rules error handling")
        void accept_invalidStatusTransition_shouldReturnError() throws Exception {
                // Set status to RESPONDER_ASSIGNED on IncidentAuthority first directly
                incidentAuthPolice.setResponseStatus("RESPONDER_ASSIGNED");
                incidentAuthorityRepository.save(incidentAuthPolice);

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("15. Accept - Generates audit log on acceptance")
        void accept_shouldGenerateAuditLog() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                List<AuditLog> logs = auditLogRepository.findAll();
                assertFalse(logs.isEmpty());
                assertTrue(logs.stream().anyMatch(l -> "EMERGENCY_ACCEPTED".equals(l.getAction())));
        }

        @Test
        @DisplayName("16. Accept - Triggers reporter push notification alert")
        void accept_shouldTriggerPushNotification() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                verify(pushNotificationProvider).send(eq("bob-token"), contains("Emergency Accepted"), anyString(),
                                anyMap());
        }

        @Test
        @DisplayName("17. Accept - Non-authority users cannot execute acceptance")
        void accept_regularUser_shouldReturnForbidden() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", userJwt))
                                .andExpect(status().isForbidden());
        }

        // ==========================================
        // REJECT EMERGENCY (5 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("18. Reject - Rejects NOTIFIED emergency with valid reasoning")
        void reject_validNotified_shouldSucceed() throws Exception {
                EmergencyRejectRequest req = new EmergencyRejectRequest("Out of jurisdiction range");

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/reject")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isNoContent());

                IncidentAuthority ia = incidentAuthorityRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();
                assertEquals("REJECTED", ia.getResponseStatus());
                assertEquals("Out of jurisdiction range", ia.getReason());
        }

        @Test
        @DisplayName("19. Reject - Rejection is idempotent")
        void reject_idempotent_shouldAllowSameState() throws Exception {
                EmergencyRejectRequest req = new EmergencyRejectRequest("Duplicate");

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/reject")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isNoContent());

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/reject")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("20. Reject - Already accepted incident cannot be rejected")
        void reject_acceptedIncident_shouldFail() throws Exception {
                // Accept first
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                EmergencyRejectRequest req = new EmergencyRejectRequest("No longer needed");
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/reject")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("21. Reject - Saves auditing details")
        void reject_auditingLog_shouldRecord() throws Exception {
                EmergencyRejectRequest req = new EmergencyRejectRequest("Incorrect classification");

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/reject")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isNoContent());

                List<AuditLog> logs = auditLogRepository.findAll();
                assertFalse(logs.isEmpty());
                assertTrue(logs.stream().anyMatch(l -> "EMERGENCY_REJECTED".equals(l.getAction())));
        }

        @Test
        @DisplayName("22. Reject - Forbidden for non-authority roles")
        void reject_regularUser_shouldReturnForbidden() throws Exception {
                EmergencyRejectRequest req = new EmergencyRejectRequest("Test");
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/reject")
                                .header("Authorization", userJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isForbidden());
        }

        // ==========================================
        // ASSIGN RESPONDER (6 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("23. Assign - Assigns responder to accepted emergency")
        void assign_validDetails_shouldSucceed() throws Exception {
                // First accept
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest req = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234", 15);

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("RESPONDER_ASSIGNED"))
                                .andExpect(jsonPath("$.responderName").value("Officer Dave"))
                                .andExpect(jsonPath("$.etaMinutes").value(15));
        }

        @Test
        @DisplayName("24. Assign - Fails when emergency rescue response is not accepted yet")
        void assign_notAccepted_shouldFail() throws Exception {
                ResponderAssignmentRequest req = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234", 15);

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest()); // Rescue response doesn't exist
        }

        @Test
        @DisplayName("25. Assign - Idempotent response assignment")
        void assign_idempotentDetailAssign_shouldSucceed() throws Exception {
                // Accept and assign
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest req = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234", 15);

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk());

                // Repeated assign
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("26. Assign - Validates persisted detail records")
        void assign_verifyPersistedDetails() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest req = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234", 15);

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();
                assertEquals("Officer Dave", rr.getResponderName());
                assertEquals("9911223344", rr.getResponderContact());
                assertEquals("KA03H1234", rr.getVehicleNumber());
                assertEquals(15, rr.getEtaMinutes());
        }

        @Test
        @DisplayName("27. Assign - Generates audit log on responder assigned")
        void assign_auditLogged() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest req = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234", 15);

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk());

                List<AuditLog> logs = auditLogRepository.findAll();
                assertTrue(logs.stream().anyMatch(l -> "RESPONDER_ASSIGNED".equals(l.getAction())));
        }

        @Test
        @DisplayName("28. Assign - Dispatches push warning with details to emergency reporter")
        void assign_reporterPushNotification() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest req = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234", 15);

                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk());

                verify(pushNotificationProvider).send(eq("bob-token"), contains("Responder Assigned"),
                                contains("Officer Dave"),
                                anyMap());
        }

        // ==========================================
        // MARK EN ROUTE (3 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("29. Mark En Route - Transition status to EN_ROUTE succeeds")
        void enRoute_validTransition_shouldSucceed() throws Exception {
                // Accept and assign
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest assignReq = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234",
                                15);
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "EN_ROUTE"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("EN_ROUTE"));

                RescueResponse updated = rescueResponseRepository.findById(rr.getId()).orElseThrow();
                assertEquals("EN_ROUTE", updated.getStatus());
                assertNotNull(updated.getDepartedAt());

                // Check audit log and push alert
                List<AuditLog> logs = auditLogRepository.findAll();
                assertTrue(logs.stream().anyMatch(l -> "RESPONDER_EN_ROUTE".equals(l.getAction())));
                verify(pushNotificationProvider).send(eq("bob-token"), contains("Responder En Route"), anyString(),
                                anyMap());
        }

        @Test
        @DisplayName("30. Mark En Route - Fails when current state is not RESPONDER_ASSIGNED")
        void enRoute_invalidTransition_shouldFail() throws Exception {
                // Accept but do not assign responder
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "EN_ROUTE"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("31. Mark En Route - Idempotent en-route updates")
        void enRoute_idempotent_shouldAllowSameState() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest assignReq = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234",
                                15);
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "EN_ROUTE"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "EN_ROUTE"))
                                .andExpect(status().isOk());
        }

        // ==========================================
        // MARK ARRIVED (3 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("32. Mark Arrived - Transition status to ARRIVED succeeds")
        void arrived_validTransition_shouldSucceed() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest assignReq = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234",
                                15);
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "EN_ROUTE"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "ARRIVED"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("ARRIVED"));

                RescueResponse updated = rescueResponseRepository.findById(rr.getId()).orElseThrow();
                assertEquals("ARRIVED", updated.getStatus());
                assertNotNull(updated.getArrivedAt());

                // Check audit log and push alert
                List<AuditLog> logs = auditLogRepository.findAll();
                assertTrue(logs.stream().anyMatch(l -> "RESPONDER_ARRIVED".equals(l.getAction())));
                verify(pushNotificationProvider).send(eq("bob-token"), contains("Responder Arrived"), anyString(),
                                anyMap());
        }

        @Test
        @DisplayName("33. Mark Arrived - Fails when status is not EN_ROUTE")
        void arrived_invalidTransition_shouldFail() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "ARRIVED"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("34. Mark Arrived - Idempotency of arrived status updates")
        void arrived_idempotent_shouldAllowSameState() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest assignReq = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234",
                                15);
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "EN_ROUTE"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "ARRIVED"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "ARRIVED"))
                                .andExpect(status().isOk());
        }

        // ==========================================
        // MARK RESOLVED (3 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("35. Mark Resolved - Transition status to RESOLVED succeeds")
        void resolved_validTransition_shouldSucceed() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest assignReq = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234",
                                15);
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "EN_ROUTE"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "ARRIVED"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "RESOLVED"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("RESOLVED"));

                RescueResponse updated = rescueResponseRepository.findById(rr.getId()).orElseThrow();
                assertEquals("RESOLVED", updated.getStatus());
                assertNotNull(updated.getCompletedAt());

                // Check audit log and push alert
                List<AuditLog> logs = auditLogRepository.findAll();
                assertTrue(logs.stream().anyMatch(l -> "RESPONDER_RESOLVED".equals(l.getAction())));
                verify(pushNotificationProvider).send(eq("bob-token"), contains("Emergency Resolved"), anyString(),
                                anyMap());
        }

        @Test
        @DisplayName("36. Mark Resolved - Fails when status is not ARRIVED")
        void resolved_invalidTransition_shouldFail() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "RESOLVED"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("37. Mark Resolved - Idempotent resolved status updates")
        void resolved_idempotent_shouldAllowSameState() throws Exception {
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest assignReq = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234",
                                15);
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk());

                RescueResponse rr = rescueResponseRepository
                                .findByEmergencyIdAndAuthorityId(testEmergency.getId(), policeAuth.getId())
                                .orElseThrow();

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "EN_ROUTE"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "ARRIVED"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "RESOLVED"))
                                .andExpect(status().isOk());

                mockMvc.perform(patch("/api/authority/responses/" + rr.getId() + "/status")
                                .header("Authorization", policeJwt)
                                .param("status", "RESOLVED"))
                                .andExpect(status().isOk());
        }

        // ==========================================
        // TRACKING SUMMARY API (1 SCENARIO)
        // ==========================================

        @Test
        @DisplayName("38. Get Tracking - Reporter can view real-time tracking details & timeline")
        void getTracking_reporterAccess_shouldSucceed() throws Exception {
                // Accept & assign responder to create tracking data
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/accept")
                                .header("Authorization", policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest assignReq = new ResponderAssignmentRequest("Officer Dave", "9911223344",
                                "KA03H1234",
                                15);
                mockMvc.perform(post("/api/authority/emergencies/" + testEmergency.getId() + "/assign-responder")
                                .header("Authorization", policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk());

                mockMvc.perform(get("/api/tracking/emergencies/" + testEmergency.getId())
                                .header("Authorization", userJwt))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.emergencyId").value(testEmergency.getId()))
                                .andExpect(jsonPath("$.activeResponses[0].status").value("RESPONDER_ASSIGNED"))
                                .andExpect(jsonPath("$.activeResponses[0].responderName").value("Officer Dave"))
                                .andExpect(jsonPath("$.timeline.length()").value(5)); // Created, Notified (Police),
                                                                                      // Notified (Hospital), Accepted,
                                                                                      // Responder Assigned
                                                                                      // Responder Assigned
        }
}
