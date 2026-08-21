package com.example.demo;

import com.example.demo.dto.DeviceTokenRequest;
import com.example.demo.dto.PushSendResult;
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

@SpringBootTest
@AutoConfigureMockMvc
public class EmergencyNotificationModuleTest {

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
        private AuthorityRepository authorityRepository;

        @Autowired
        private EmergencyContactRepository emergencyContactRepository;

        @Autowired
        private DeviceTokenRepository deviceTokenRepository;

        @Autowired
        private AiAnalysisRepository aiAnalysisRepository;

        @Autowired
        private NotificationRepository notificationRepository;

        @Autowired
        private RescueResponseRepository rescueResponseRepository;

        @Autowired
        private IncidentAuthorityRepository incidentAuthorityRepository;

        @Autowired
        private AuditLogRepository auditLogRepository;

        @MockitoBean
        private PushNotificationProvider pushNotificationProvider;

        private String jwtToken;
        private String otherUserJwtToken;
        private Long emergencyId;
        private Long otherUserEmergencyId;
        private User testUser;
        private User otherUser;

        @BeforeEach
        void setUp() throws Exception {
                // Clear repositories in dependency order
                notificationRepository.deleteAll();
                auditLogRepository.deleteAll();
                aiAnalysisRepository.deleteAll();
                deviceTokenRepository.deleteAll();
                emergencyContactRepository.deleteAll();
                rescueResponseRepository.deleteAll();
                incidentAuthorityRepository.deleteAll();
                emergencyRepository.deleteAll();
                vehicleRepository.deleteAll();
                authorityRepository.deleteAll();
                userRepository.deleteAll();

                // 1. Create registered primary test user
                String email = "notify" + System.currentTimeMillis() + "@example.com";
                registerUser("Primary Test User", email, "9999888877", "VEHICLE_OWNER");
                jwtToken = loginUser(email);
                testUser = userRepository.findByEmail(email).orElseThrow();

                // 2. Create another user for isolation/auth checks
                String otherEmail = "other" + System.currentTimeMillis() + "@example.com";
                registerUser("Other User", otherEmail, "7777888899", "VEHICLE_OWNER");
                otherUserJwtToken = loginUser(otherEmail);
                otherUser = userRepository.findByEmail(otherEmail).orElseThrow();

                // 3. Create vehicles and emergencies
                Vehicle vehicle = vehicleRepository.save(Vehicle.builder()
                                .owner(testUser)
                                .vehicleNumber("KA05MB9999")
                                .vehicleType("CAR")
                                .build());

                Emergency emergency = emergencyRepository.save(Emergency.builder()
                                .user(testUser)
                                .vehicle(vehicle)
                                .emergencyType("COLLISION")
                                .latitude(12.9716)
                                .longitude(77.5946)
                                .formattedAddress("123 Main St, Bangalore")
                                .status("CREATED")
                                .build());
                emergencyId = emergency.getId();

                Vehicle otherVehicle = vehicleRepository.save(Vehicle.builder()
                                .owner(otherUser)
                                .vehicleNumber("KA05MB1111")
                                .vehicleType("BIKE")
                                .build());

                Emergency otherEmergency = emergencyRepository.save(Emergency.builder()
                                .user(otherUser)
                                .vehicle(otherVehicle)
                                .emergencyType("BREAKDOWN")
                                .latitude(12.9720)
                                .longitude(77.5950)
                                .status("CREATED")
                                .build());
                otherUserEmergencyId = otherEmergency.getId();

                // Stub default push provider result to Success
                when(pushNotificationProvider.send(anyString(), anyString(), anyString(), anyMap()))
                                .thenReturn(PushSendResult.builder().success(true).providerMessageId("msg-ok").build());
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
        // DEVICE TOKEN MANAGEMENT (10 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("1. Register device token with valid details should create token")
        void registerToken_validDetails_shouldCreate() throws Exception {
                DeviceTokenRequest req = new DeviceTokenRequest("token123", "ANDROID");

                mockMvc.perform(post("/api/device-tokens")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.token").value("token123"))
                                .andExpect(jsonPath("$.platform").value("ANDROID"))
                                .andExpect(jsonPath("$.active").value(true));

                var list = deviceTokenRepository.findByUserAndActiveTrue(testUser);
                assertEquals(1, list.size());
                assertEquals("token123", list.get(0).getToken());
        }

        @Test
        @DisplayName("2. Register duplicate device token should preserve/activate single token record")
        void registerToken_duplicate_shouldPreserveAndActivate() throws Exception {
                DeviceToken existing = deviceTokenRepository.save(DeviceToken.builder()
                                .user(testUser)
                                .token("token123")
                                .platform("IOS")
                                .active(false)
                                .build());

                DeviceTokenRequest req = new DeviceTokenRequest("token123", "IOS");

                mockMvc.perform(post("/api/device-tokens")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk());

                var list = deviceTokenRepository.findByUserAndActiveTrue(testUser);
                assertEquals(1, list.size());
                assertEquals(existing.getId(), list.get(0).getId());
                assertTrue(list.get(0).getActive());
        }

        @Test
        @DisplayName("3. Register token with invalid platform returns 400")
        void registerToken_invalidPlatform_shouldReturn400() throws Exception {
                DeviceTokenRequest req = new DeviceTokenRequest("token123", ""); // empty platform

                mockMvc.perform(post("/api/device-tokens")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("4. Register token with empty token string returns 400")
        void registerToken_emptyToken_shouldReturn400() throws Exception {
                DeviceTokenRequest req = new DeviceTokenRequest(" ", "ANDROID");

                mockMvc.perform(post("/api/device-tokens")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("5. Register token without auth header returns 403")
        void registerToken_noAuth_shouldReturn401() throws Exception {
                DeviceTokenRequest req = new DeviceTokenRequest("token123", "ANDROID");

                mockMvc.perform(post("/api/device-tokens")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("6. Delete device token owned by user returns 204")
        void deleteToken_owned_shouldDeactivateOrDelete() throws Exception {
                DeviceToken token = deviceTokenRepository.save(DeviceToken.builder()
                                .user(testUser)
                                .token("token-delete")
                                .platform("ANDROID")
                                .active(true)
                                .build());

                mockMvc.perform(delete("/api/device-tokens/" + token.getId())
                                .header("Authorization", jwtToken))
                                .andExpect(status().isNoContent());

                var opt = deviceTokenRepository.findById(token.getId());
                assertTrue(opt.isEmpty() || !opt.get().getActive());
        }

        @Test
        @DisplayName("7. Delete device token that does not exist returns 404")
        void deleteToken_notFound_shouldReturn404() throws Exception {
                mockMvc.perform(delete("/api/device-tokens/99999")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("8. Delete device token owned by another user returns 403 Forbidden security check")
        void deleteToken_otherUser_shouldReturn404() throws Exception {
                DeviceToken otherToken = deviceTokenRepository.save(DeviceToken.builder()
                                .user(otherUser)
                                .token("token-other")
                                .platform("IOS")
                                .active(true)
                                .build());

                mockMvc.perform(delete("/api/device-tokens/" + otherToken.getId())
                                .header("Authorization", jwtToken))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("9. Delete device token without authentication returns 403")
        void deleteToken_noAuth_shouldReturn401() throws Exception {
                mockMvc.perform(delete("/api/device-tokens/1"))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("10. Multiple active device tokens can be registered under a single user account")
        void registerToken_multipleActive_shouldCreateAll() throws Exception {
                mockMvc.perform(post("/api/device-tokens")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new DeviceTokenRequest("tokenA", "ANDROID"))))
                                .andExpect(status().isOk());

                mockMvc.perform(post("/api/device-tokens")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new DeviceTokenRequest("tokenB", "IOS"))))
                                .andExpect(status().isOk());

                var list = deviceTokenRepository.findByUserAndActiveTrue(testUser);
                assertEquals(2, list.size());
        }

        // ==========================================
        // EMERGENCY CONTACTS OWNERSHIP (10 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("11. Create emergency contact with valid details should succeed")
        void createContact_valid_shouldSucceed() throws Exception {
                EmergencyContact contact = EmergencyContact.builder()
                                .name("Mom")
                                .relationship("MOTHER")
                                .phone("9999888877")
                                .priority(1)
                                .active(true)
                                .build();

                mockMvc.perform(post("/api/emergency-contacts")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(contact)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.name").value("Mom"))
                                .andExpect(jsonPath("$.relationship").value("MOTHER"));

                var contacts = emergencyContactRepository.findByUser(testUser);
                assertEquals(1, contacts.size());
                assertEquals("Mom", contacts.get(0).getName());
        }

        @Test
        @DisplayName("12. Create emergency contact with blank name returns 400")
        void createContact_blankName_shouldReturn400() throws Exception {
                EmergencyContact contact = EmergencyContact.builder()
                                .name("")
                                .relationship("FATHER")
                                .phone("9876543210")
                                .priority(2)
                                .active(true)
                                .build();

                mockMvc.perform(post("/api/emergency-contacts")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(contact)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("13. Create emergency contact with empty phone returns 400")
        void createContact_emptyPhone_shouldReturn400() throws Exception {
                EmergencyContact contact = EmergencyContact.builder()
                                .name("Dad")
                                .relationship("FATHER")
                                .phone("  ")
                                .priority(2)
                                .active(true)
                                .build();

                mockMvc.perform(post("/api/emergency-contacts")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(contact)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("14. Get emergency contact owned by user returns 200")
        void getContact_owned_shouldReturn200() throws Exception {
                EmergencyContact contact = emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("Brother")
                                .relationship("BROTHER")
                                .phone("7788990011")
                                .priority(2)
                                .active(true)
                                .build());

                mockMvc.perform(get("/api/emergency-contacts/" + contact.getId())
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Brother"));
        }

        @Test
        @DisplayName("15. Get emergency contact owned by another user returns obscene 404")
        void getContact_otherUser_shouldReturn404() throws Exception {
                EmergencyContact contact = emergencyContactRepository.save(EmergencyContact.builder()
                                .user(otherUser)
                                .name("Sister")
                                .relationship("SISTER")
                                .phone("6677889900")
                                .priority(1)
                                .active(true)
                                .build());

                mockMvc.perform(get("/api/emergency-contacts/" + contact.getId())
                                .header("Authorization", jwtToken))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("16. Get all emergency contacts returns only contacts belonging to actual user")
        void getAllContacts_shouldReturnOnlyUserContacts() throws Exception {
                emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("My Contact")
                                .relationship("FRIEND")
                                .phone("123")
                                .active(true)
                                .build());

                emergencyContactRepository.save(EmergencyContact.builder()
                                .user(otherUser)
                                .name("Other Contact")
                                .relationship("FRIEND")
                                .phone("456")
                                .active(true)
                                .build());

                mockMvc.perform(get("/api/emergency-contacts")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].name").value("My Contact"));
        }

        @Test
        @DisplayName("17. Update emergency contact owned by user returns 200")
        void updateContact_owned_shouldSucceed() throws Exception {
                EmergencyContact contact = emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("Spouse")
                                .relationship("WIFE")
                                .phone("1111")
                                .active(true)
                                .build());

                contact.setName("Partner");

                mockMvc.perform(put("/api/emergency-contacts/" + contact.getId())
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(contact)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Partner"));
        }

        @Test
        @DisplayName("18. Update emergency contact owned by another user returns 404")
        void updateContact_otherUser_shouldReturn404() throws Exception {
                EmergencyContact contact = emergencyContactRepository.save(EmergencyContact.builder()
                                .user(otherUser)
                                .name("Spouse")
                                .relationship("WIFE")
                                .phone("1111")
                                .active(true)
                                .build());

                contact.setName("Partner");

                mockMvc.perform(put("/api/emergency-contacts/" + contact.getId())
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(contact)))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("19. Delete emergency contact owned by user returns 204")
        void deleteContact_owned_shouldSucceed() throws Exception {
                EmergencyContact contact = emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("Friend")
                                .relationship("FRIEND")
                                .phone("2222")
                                .active(true)
                                .build());

                mockMvc.perform(delete("/api/emergency-contacts/" + contact.getId())
                                .header("Authorization", jwtToken))
                                .andExpect(status().isNoContent());

                assertTrue(emergencyContactRepository.findById(contact.getId()).isEmpty());
        }

        @Test
        @DisplayName("20. Delete emergency contact owned by another user returns 404")
        void deleteContact_otherUser_shouldReturn404() throws Exception {
                EmergencyContact contact = emergencyContactRepository.save(EmergencyContact.builder()
                                .user(otherUser)
                                .name("Friend")
                                .relationship("FRIEND")
                                .phone("2222")
                                .active(true)
                                .build());

                mockMvc.perform(delete("/api/emergency-contacts/" + contact.getId())
                                .header("Authorization", jwtToken))
                                .andExpect(status().isNotFound());

                assertTrue(emergencyContactRepository.findById(contact.getId()).isPresent());
        }

        // ==========================================
        // NOTIFICATION DISPATCH (12 SCENARIOS)
        // ==========================================

        @Test
        @DisplayName("21. Dispatch push notifications with valid AI summary, coordinates, contacts and db authorities returns 200 COMPLETED")
        void sendNotifications_validDispatch_shouldSucceed() throws Exception {
                // AI analysis recommending emergency service
                aiAnalysisRepository.save(AiAnalysis.builder()
                                .emergencyId(emergencyId)
                                .severity("CRITICAL")
                                .severityScore(0.95)
                                .incidentTypes("[\"COLLISION\"]")
                                .aiSummary("Severe collision involving car")
                                .recommendedServices("[\"AMBULANCE\"]")
                                .analyzedAt(LocalDateTime.now())
                                .build());

                // Family contact registered user with active device token
                User contactUser = userRepository.save(User.builder()
                                .fullName("Contact User")
                                .email("cuser@example.com")
                                .phone("9876543210")
                                .role("BYSTANDER")
                                .passwordHash("dummy-hash")
                                .active(true)
                                .build());

                deviceTokenRepository.save(DeviceToken.builder()
                                .user(contactUser)
                                .token("con-token-1")
                                .platform("ANDROID")
                                .active(true)
                                .build());

                emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("Contact User")
                                .relationship("MOTHER")
                                .phone("9876543210")
                                .active(true)
                                .build());

                // Registered nearby DB Authority matching type AMBULANCE & within 10km
                // (emergency is at 12.9716, 77.5946)
                Authority authority = authorityRepository.save(Authority.builder()
                                .name("City General Ambulance")
                                .authorityType("AMBULANCE")
                                .email("cityamb@example.com")
                                .latitude(12.9730)
                                .longitude(77.5950)
                                .active(true)
                                .build());

                User authUser = userRepository.save(User.builder()
                                .fullName("Auth User")
                                .email("cityamb@example.com")
                                .phone("11223344")
                                .role("AUTHORITY")
                                .passwordHash("dummy-hash")
                                .active(true)
                                .build());

                deviceTokenRepository.save(DeviceToken.builder()
                                .user(authUser)
                                .token("auth-token-1")
                                .platform("IOS")
                                .active(true)
                                .build());

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("COMPLETED"))
                                .andExpect(jsonPath("$.totalRecipients").value(2))
                                .andExpect(jsonPath("$.sent").value(2))
                                .andExpect(jsonPath("$.failed").value(0));

                // Verify notification logs saved
                List<Notification> logged = notificationRepository.findAll();
                assertEquals(2, logged.size());
                assertTrue(logged.stream().allMatch(n -> n.getDeliveryStatus().equals("SENT")));
        }

        @Test
        @DisplayName("22. Dispatch notifications when AI analysis is missing returns 400")
        void sendNotifications_missingAnalysis_shouldReturn400() throws Exception {
                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message")
                                                .value(containsString("AI analysis must be completed")));
        }

        @Test
        @DisplayName("23. Dispatch notifications when emergency coordinates are missing returns 400")
        void sendNotifications_missingCoordinates_shouldReturn400() throws Exception {
                aiAnalysisRepository.save(AiAnalysis.builder()
                                .emergencyId(emergencyId)
                                .severity("LOW")
                                .recommendedServices("[\"POLICE\"]")
                                .analyzedAt(LocalDateTime.now())
                                .build());

                // Remove coordinates
                Emergency emergency = emergencyRepository.findById(emergencyId).orElseThrow();
                emergency.setLatitude(null);
                emergency.setLongitude(null);
                emergencyRepository.save(emergency);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message").value(containsString("location is missing")));
        }

        @Test
        @DisplayName("24. Dispatch notifications on non-existent emergency returns 404")
        void sendNotifications_notFound_shouldReturn404() throws Exception {
                mockMvc.perform(post("/api/emergencies/88888/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("25. Dispatch notifications on an emergency owned by another user returns obscene 404")
        void sendNotifications_unauthorized_shouldReturn404() throws Exception {
                mockMvc.perform(post("/api/emergencies/" + otherUserEmergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("26. Dispatch notifications when no push-ready recipients available returns 200 NO_PUSH_RECIPIENTS")
        void sendNotifications_noPushRecipients_shouldReturnNoPushRecipients() throws Exception {
                aiAnalysisRepository.save(AiAnalysis.builder()
                                .emergencyId(emergencyId)
                                .severity("CRITICAL")
                                .recommendedServices("[\"AMBULANCE\"]")
                                .analyzedAt(LocalDateTime.now())
                                .build());

                // family contact exists but has phone number that is not registered, hence
                // pushUnavailable increases
                emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("Offline Cousin")
                                .relationship("COUSIN")
                                .phone("1122339900")
                                .active(true)
                                .build());

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("NO_PUSH_RECIPIENTS"))
                                .andExpect(jsonPath("$.pushUnavailable").value(1))
                                .andExpect(jsonPath("$.sent").value(0))
                                .andExpect(jsonPath("$.results[0].status").value("PUSH_UNAVAILABLE"));
        }

        @Test
        @DisplayName("27. Dispatch notifications with transient FCM provider failures triggers retries")
        void sendNotifications_transientFailure_shouldRetry() throws Exception {
                aiAnalysisRepository.save(AiAnalysis.builder()
                                .emergencyId(emergencyId)
                                .severity("CRITICAL")
                                .recommendedServices("[\"AMBULANCE\"]")
                                .analyzedAt(LocalDateTime.now())
                                .build());

                // Recipient setup
                User contactUser = userRepository.save(User.builder()
                                .fullName("Contact User")
                                .email("cuser_retry@example.com")
                                .phone("9876543210")
                                .role("BYSTANDER")
                                .passwordHash("dummy-hash")
                                .active(true)
                                .build());

                deviceTokenRepository.save(DeviceToken.builder()
                                .user(contactUser)
                                .token("tok-retry")
                                .platform("ANDROID")
                                .active(true)
                                .build());

                emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("Contact User")
                                .relationship("MOTHER")
                                .phone("9876543210")
                                .active(true)
                                .build());

                // Stub provider to throw transient UNAVAILABLE error first, then succeed on 2nd
                // attempt
                when(pushNotificationProvider.send(anyString(), anyString(), anyString(), anyMap()))
                                .thenReturn(PushSendResult.builder().success(false).errorCode("UNAVAILABLE")
                                                .errorMessage("FCM Downtime").build())
                                .thenReturn(PushSendResult.builder().success(true).providerMessageId("retry-ok")
                                                .build());

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("COMPLETED"))
                                .andExpect(jsonPath("$.sent").value(1));

                verify(pushNotificationProvider, times(2)).send(eq("tok-retry"), anyString(), anyString(), anyMap());
        }

        @Test
        @DisplayName("28. Dispatch notifications with non-transient FCM failure deactivates token")
        void sendNotifications_invalidToken_shouldDeactivateToken() throws Exception {
                aiAnalysisRepository.save(AiAnalysis.builder()
                                .emergencyId(emergencyId)
                                .severity("HIGH")
                                .recommendedServices("[\"POLICE\"]")
                                .analyzedAt(LocalDateTime.now())
                                .build());

                User contactUser = userRepository.save(User.builder()
                                .fullName("Bad Token User")
                                .email("bad@example.com")
                                .phone("9876543210")
                                .role("BYSTANDER")
                                .passwordHash("dummy-hash")
                                .active(true)
                                .build());

                DeviceToken badToken = deviceTokenRepository.save(DeviceToken.builder()
                                .user(contactUser)
                                .token("tok-bad")
                                .platform("ANDROID")
                                .active(true)
                                .build());

                emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("Contact User")
                                .relationship("MOTHER")
                                .phone("9876543210")
                                .active(true)
                                .build());

                // Stub provider to throw invalid token error (non-transient UNREGISTERED)
                when(pushNotificationProvider.send(anyString(), anyString(), anyString(), anyMap()))
                                .thenReturn(PushSendResult.builder().success(false).errorCode("UNREGISTERED")
                                                .errorMessage("Unregistered token").build());

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("FAILED"))
                                .andExpect(jsonPath("$.failed").value(1));

                // Check token is deactivated
                var refreshed = deviceTokenRepository.findById(badToken.getId()).orElseThrow();
                assertFalse(refreshed.getActive());
        }

        @Test
        @DisplayName("29. Repeated notification dispatch requests within 1-minute deduplication window are prevented")
        void sendNotifications_duplicateDispatch_shouldBlockAndDeduplicate() throws Exception {
                aiAnalysisRepository.save(AiAnalysis.builder()
                                .emergencyId(emergencyId)
                                .severity("HIGH")
                                .recommendedServices("[\"POLICE\"]")
                                .analyzedAt(LocalDateTime.now())
                                .build());

                User contactUser = userRepository.save(User.builder()
                                .fullName("Active User")
                                .email("active_test@example.com")
                                .phone("9876543210")
                                .role("BYSTANDER")
                                .passwordHash("dummy-hash")
                                .active(true)
                                .build());

                deviceTokenRepository.save(DeviceToken.builder()
                                .user(contactUser)
                                .token("active-tok")
                                .platform("ANDROID")
                                .active(true)
                                .build());

                emergencyContactRepository.save(EmergencyContact.builder()
                                .user(testUser)
                                .name("Contact User")
                                .relationship("MOTHER")
                                .phone("9876543210")
                                .active(true)
                                .build());

                // First Dispatch
                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("COMPLETED"));

                // Second Dispatch within seconds (should return duplicate response directly
                // without calling provider again)
                reset(pushNotificationProvider);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/notifications/send")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("COMPLETED"))
                                .andExpect(jsonPath("$.batchId").value("duplicate-prevented"));

                verifyNoInteractions(pushNotificationProvider);
        }

        @Test
        @DisplayName("30. Get notifications sent for a specific emergency returns status list")
        void getNotifications_history_shouldReturnHistory() throws Exception {
                Notification dummy = notificationRepository.save(Notification.builder()
                                .emergency(emergencyRepository.findById(emergencyId).orElseThrow())
                                .recipientUser(testUser)
                                .notificationType("PUSH")
                                .title("Dummy Alert")
                                .message("Dummy Body")
                                .deliveryStatus("SENT")
                                .createdAt(LocalDateTime.now())
                                .build());

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/notifications")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].message").value("Dummy Body"));
        }

        @Test
        @DisplayName("31. Mark notification as read changes deliveryStatus to READ")
        void markAsRead_valid_shouldUpdateStatus() throws Exception {
                Notification dummy = notificationRepository.save(Notification.builder()
                                .emergency(emergencyRepository.findById(emergencyId).orElseThrow())
                                .recipientUser(testUser)
                                .notificationType("PUSH")
                                .title("Test Alert")
                                .message("Test message")
                                .deliveryStatus("SENT")
                                .createdAt(LocalDateTime.now())
                                .build());

                mockMvc.perform(patch("/api/notifications/" + dummy.getId() + "/read")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.deliveryStatus").value("READ"))
                                .andExpect(jsonPath("$.readAt").isNotEmpty());
        }

        @Test
        @DisplayName("32. Mark notification belonging to another user as read returns 403 Forbidden")
        void markAsRead_unauthorizedOtherUser_shouldReturn403() throws Exception {
                Notification dummy = notificationRepository.save(Notification.builder()
                                .emergency(emergencyRepository.findById(emergencyId).orElseThrow())
                                .recipientUser(otherUser) // belongs to other user
                                .notificationType("PUSH")
                                .title("Other Alert")
                                .message("Other Message")
                                .deliveryStatus("SENT")
                                .createdAt(LocalDateTime.now())
                                .build());

                mockMvc.perform(patch("/api/notifications/" + dummy.getId() + "/read")
                                .header("Authorization", jwtToken)) // logged as primary user
                                .andExpect(status().isForbidden());
        }

        // Helper functions
        private static org.hamcrest.Matcher<String> containsString(String expected) {
                return org.hamcrest.CoreMatchers.containsString(expected);
        }
}
