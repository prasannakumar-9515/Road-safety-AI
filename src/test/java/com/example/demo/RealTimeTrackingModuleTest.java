package com.example.demo;

import com.example.demo.auth.AuthResponse;
import com.example.demo.config.WebSocketSecurityInterceptor;
import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.provider.PushNotificationProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.MediaType;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
public class RealTimeTrackingModuleTest {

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
        private DeviceTokenRepository deviceTokenRepository;

        @Autowired
        private VehicleRepository vehicleRepository;

        @Autowired
        private AuditLogRepository auditLogRepository;

        @Autowired
        private NotificationRepository notificationRepository;

        @Autowired
        private WebSocketSecurityInterceptor securityInterceptor;

        @MockitoBean
        private PushNotificationProvider pushNotificationProvider;

        @MockitoBean
        private SimpMessagingTemplate messagingTemplate;

        private String policeJwt;
        private String reporterJwt;
        private String strangerJwt;

        private User reporterUser;
        private User strangerUser;

        private Authority policeAuth;
        private Emergency emergency;
        private RescueResponse rescueResponse;

        @BeforeEach
        void setUp() throws Exception {
                rescueResponseRepository.deleteAll();
                incidentAuthorityRepository.deleteAll();
                notificationRepository.deleteAll();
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

                // 2. Create Reporter
                registerUser("Reporter Bob", "bob@example.com", "1111222233", "VEHICLE_OWNER");
                reporterJwt = loginUser("bob@example.com");
                reporterUser = userRepository.findByEmail("bob@example.com").orElseThrow();

                // 3. Create Stranger User (unrelated to incident)
                registerUser("Stranger Joe", "joe@example.com", "5555666677", "VEHICLE_OWNER");
                strangerJwt = loginUser("joe@example.com");
                strangerUser = userRepository.findByEmail("joe@example.com").orElseThrow();

                // 4. Create Incident
                Vehicle bobVehicle = vehicleRepository.save(Vehicle.builder()
                                .owner(reporterUser)
                                .vehicleNumber("KA03H1234")
                                .vehicleType("CAR")
                                .build());

                emergency = emergencyRepository.save(Emergency.builder()
                                .user(reporterUser)
                                .vehicle(bobVehicle)
                                .emergencyType("COLLISION")
                                .latitude(12.9715)
                                .longitude(77.5945)
                                .formattedAddress("MG Road, Bangalore")
                                .status("CREATED")
                                .build());

                // Assign emergency to police
                incidentAuthorityRepository.save(IncidentAuthority.builder()
                                .emergency(emergency)
                                .authority(policeAuth)
                                .responseStatus("NOTIFIED")
                                .createdAt(LocalDateTime.now())
                                .build());

                // Mock FCM push provider to return success
                when(pushNotificationProvider.send(anyString(), anyString(), anyString(), anyMap()))
                                .thenReturn(PushSendResult.builder().success(true).providerMessageId("mock-msg-id")
                                                .build());

                // Call REST accept and assign to create RescueResponse rr
                mockMvc.perform(post("/api/authority/emergencies/" + emergency.getId() + "/accept")
                                .header("Authorization", "Bearer " + policeJwt))
                                .andExpect(status().isOk());

                ResponderAssignmentRequest assignReq = new ResponderAssignmentRequest();
                assignReq.setResponderName("Officer David");
                assignReq.setResponderContact("0987654321");
                assignReq.setVehicleNumber("KA03G9876");
                assignReq.setEtaMinutes(15);

                MvcResult result = mockMvc
                                .perform(post("/api/authority/emergencies/" + emergency.getId() + "/assign-responder")
                                                .header("Authorization", "Bearer " + policeJwt)
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk())
                                .andReturn();

                RescueResponseResponse responseDto = objectMapper.readValue(
                                result.getResponse().getContentAsString(),
                                RescueResponseResponse.class);
                rescueResponse = rescueResponseRepository.findById(responseDto.getResponseId()).orElseThrow();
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

                AuthResponse response = objectMapper.readValue(result.getResponse().getContentAsString(),
                                AuthResponse.class);
                return response.getToken();
        }

        @Test
        @DisplayName("PATCH /api/responses/{responseId}/location - Success")
        void testPatchLocationSuccess() throws Exception {
                LocationUpdateRequest locReq = new LocationUpdateRequest(13.0827, 80.2707);

                mockMvc.perform(patch("/api/responses/" + rescueResponse.getId() + "/location")
                                .header("Authorization", "Bearer " + policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(locReq)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("RESPONDER_ASSIGNED"));

                // Verify entity updated in DB
                RescueResponse updated = rescueResponseRepository.findById(rescueResponse.getId()).orElseThrow();
                assertEquals(13.0827, updated.getCurrentLatitude());
                assertEquals(80.2707, updated.getCurrentLongitude());
                assertNotNull(updated.getLocationUpdatedAt());

                // Verify WebSocket broadcast called on the correct topic
                String expectedTopic = "/topic/responses/" + rescueResponse.getId() + "/location";
                ArgumentCaptor<ResponderLocationUpdatePayload> captor = ArgumentCaptor
                                .forClass(ResponderLocationUpdatePayload.class);
                verify(messagingTemplate, atLeastOnce()).convertAndSend(eq(expectedTopic), captor.capture());

                ResponderLocationUpdatePayload broadcastPayload = captor.getValue();
                assertEquals(rescueResponse.getId(), broadcastPayload.getResponseId());
                assertEquals(13.0827, broadcastPayload.getLatitude());
                assertEquals(80.2707, broadcastPayload.getLongitude());
        }

        @Test
        @DisplayName("PATCH /api/responses/{responseId}/location - Forbidden")
        void testPatchLocationForbidden() throws Exception {
                LocationUpdateRequest locReq = new LocationUpdateRequest(13.0827, 80.2707);

                // Stranger Joe tries to update
                mockMvc.perform(patch("/api/responses/" + rescueResponse.getId() + "/location")
                                .header("Authorization", "Bearer " + strangerJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(locReq)))
                                .andExpect(status().isForbidden());

                // Reporter Bob tries to update
                mockMvc.perform(patch("/api/responses/" + rescueResponse.getId() + "/location")
                                .header("Authorization", "Bearer " + reporterJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(locReq)))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("PATCH /api/responses/{responseId}/location - Invalid coordinates")
        void testPatchLocationInvalid() throws Exception {
                // Out of bounds latitude
                LocationUpdateRequest locReq1 = new LocationUpdateRequest(95.0, 80.2707);
                mockMvc.perform(patch("/api/responses/" + rescueResponse.getId() + "/location")
                                .header("Authorization", "Bearer " + policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(locReq1)))
                                .andExpect(status().isBadRequest());

                // Out of bounds longitude
                LocationUpdateRequest locReq2 = new LocationUpdateRequest(13.0827, -190.0);
                mockMvc.perform(patch("/api/responses/" + rescueResponse.getId() + "/location")
                                .header("Authorization", "Bearer " + policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(locReq2)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("PATCH /api/responses/{responseId}/eta - Success")
        void testPatchEtaSuccess() throws Exception {
                EtaUpdateRequest etaReq = new EtaUpdateRequest(25);

                mockMvc.perform(patch("/api/responses/" + rescueResponse.getId() + "/eta")
                                .header("Authorization", "Bearer " + policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(etaReq)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.etaMinutes").value(25));

                // Verify entity updated in DB
                RescueResponse updated = rescueResponseRepository.findById(rescueResponse.getId()).orElseThrow();
                assertEquals(25, updated.getEtaMinutes());

                // Verify WebSocket broadcast on emergency updates topic
                String expectedTopic = "/topic/emergencies/" + emergency.getId() + "/updates";
                ArgumentCaptor<RescueResponseResponse> captor = ArgumentCaptor.forClass(RescueResponseResponse.class);
                verify(messagingTemplate, atLeastOnce()).convertAndSend(eq(expectedTopic), captor.capture());

                RescueResponseResponse broadcastPayload = captor.getValue();
                assertEquals(rescueResponse.getId(), broadcastPayload.getResponseId());
                assertEquals(25, broadcastPayload.getEtaMinutes());
        }

        @Test
        @DisplayName("PATCH /api/responses/{responseId}/eta - Forbidden")
        void testPatchEtaForbidden() throws Exception {
                EtaUpdateRequest etaReq = new EtaUpdateRequest(25);

                mockMvc.perform(patch("/api/responses/" + rescueResponse.getId() + "/eta")
                                .header("Authorization", "Bearer " + strangerJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(etaReq)))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("PATCH /api/responses/{responseId}/eta - Invalid value")
        void testPatchEtaInvalid() throws Exception {
                EtaUpdateRequest etaReq = new EtaUpdateRequest(-5);

                mockMvc.perform(patch("/api/responses/" + rescueResponse.getId() + "/eta")
                                .header("Authorization", "Bearer " + policeJwt)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(etaReq)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("STOMP Interceptor Subscription - Authorized Emergency Updates")
        void testWebSocketSubscriptionEmergencySuccess() {
                // Reporter Bob should be allowed
                Principal bobPrincipal = new UsernamePasswordAuthenticationToken("bob@example.com", null);
                Message<?> bobMsg = createStompSubscribeMessage("/topic/emergencies/" + emergency.getId() + "/updates",
                                bobPrincipal, "VEHICLE_OWNER");
                assertNotNull(securityInterceptor.preSend(bobMsg, mock(MessageChannel.class)));

                // Assigned authority (Police) should be allowed
                Principal policePrincipal = new UsernamePasswordAuthenticationToken("police@example.com", null);
                Message<?> policeMsg = createStompSubscribeMessage(
                                "/topic/emergencies/" + emergency.getId() + "/updates",
                                policePrincipal, "AUTHORITY");
                assertNotNull(securityInterceptor.preSend(policeMsg, mock(MessageChannel.class)));

                // Admin should be allowed
                Principal adminPrincipal = new UsernamePasswordAuthenticationToken("admin@example.com", null);
                Message<?> adminMsg = createStompSubscribeMessage(
                                "/topic/emergencies/" + emergency.getId() + "/updates",
                                adminPrincipal, "ADMIN");
                assertNotNull(securityInterceptor.preSend(adminMsg, mock(MessageChannel.class)));
        }

        @Test
        @DisplayName("STOMP Interceptor Subscription - Unauthorized Emergency Updates")
        void testWebSocketSubscriptionEmergencyUnauthorized() {
                // Stranger joe should be blocked
                Principal joePrincipal = new UsernamePasswordAuthenticationToken("joe@example.com", null);
                Message<?> joeMsg = createStompSubscribeMessage("/topic/emergencies/" + emergency.getId() + "/updates",
                                joePrincipal, "VEHICLE_OWNER");

                assertThrows(MessageDeliveryException.class, () -> {
                        securityInterceptor.preSend(joeMsg, mock(MessageChannel.class));
                });
        }

        @Test
        @DisplayName("STOMP Interceptor Subscription - Authorized Response Location Updates")
        void testWebSocketSubscriptionLocationSuccess() {
                // Reporter Bob should be allowed to view responder location
                Principal bobPrincipal = new UsernamePasswordAuthenticationToken("bob@example.com", null);
                Message<?> bobMsg = createStompSubscribeMessage(
                                "/topic/responses/" + rescueResponse.getId() + "/location",
                                bobPrincipal, "VEHICLE_OWNER");
                assertNotNull(securityInterceptor.preSend(bobMsg, mock(MessageChannel.class)));

                // Responder authority should be allowed to view own responder
                Principal policePrincipal = new UsernamePasswordAuthenticationToken("police@example.com", null);
                Message<?> policeMsg = createStompSubscribeMessage(
                                "/topic/responses/" + rescueResponse.getId() + "/location",
                                policePrincipal, "AUTHORITY");
                assertNotNull(securityInterceptor.preSend(policeMsg, mock(MessageChannel.class)));
        }

        @Test
        @DisplayName("STOMP Interceptor Subscription - Unauthorized Response Location Updates")
        void testWebSocketSubscriptionLocationUnauthorized() {
                // Stranger joe should be blocked
                Principal joePrincipal = new UsernamePasswordAuthenticationToken("joe@example.com", null);
                Message<?> joeMsg = createStompSubscribeMessage(
                                "/topic/responses/" + rescueResponse.getId() + "/location",
                                joePrincipal, "VEHICLE_OWNER");

                assertThrows(MessageDeliveryException.class, () -> {
                        securityInterceptor.preSend(joeMsg, mock(MessageChannel.class));
                });
        }

        private Message<?> createStompSubscribeMessage(String destination, Principal principal, String role) {
                StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
                accessor.setDestination(destination);
                accessor.setUser(principal);
                accessor.setSessionId("session123");
                accessor.setSessionAttributes(new HashMap<>());
                accessor.getSessionAttributes().put("email", principal.getName());
                accessor.getSessionAttributes().put("role", role);

                return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
        }
}
