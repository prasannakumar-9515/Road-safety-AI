package com.example.demo;

import com.example.demo.dto.EmergencyLocationRequest;
import com.example.demo.dto.NearbyPlace;
import com.example.demo.entity.AiAnalysis;
import com.example.demo.entity.Authority;
import com.example.demo.entity.Emergency;
import com.example.demo.entity.NearbyService;
import com.example.demo.repository.*;
import com.example.demo.provider.GeocodingProvider;
import com.example.demo.provider.NearbyPlacesProvider;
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
public class EmergencyLocationModuleTest {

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
        private NearbyServiceRepository nearbyServiceRepository;

        @Autowired
        private AiAnalysisRepository aiAnalysisRepository;

        @Autowired
        private RescueResponseRepository rescueResponseRepository;

        @Autowired
        private IncidentAuthorityRepository incidentAuthorityRepository;

        @Autowired
        private NotificationRepository notificationRepository;

        @Autowired
        private AuditLogRepository auditLogRepository;

        @Autowired
        private DeviceTokenRepository deviceTokenRepository;

        @Autowired
        private EmergencyContactRepository emergencyContactRepository;

        @MockitoBean
        private GeocodingProvider geocodingProvider;

        @MockitoBean
        private NearbyPlacesProvider nearbyPlacesProvider;

        private String jwtToken;
        private String otherUserJwtToken;
        private Long emergencyId;
        private Long otherUserEmergencyId;

        @BeforeEach
        void setUp() throws Exception {
                // Clear repositories to start with a fresh slate
                notificationRepository.deleteAll();
                auditLogRepository.deleteAll();
                deviceTokenRepository.deleteAll();
                emergencyContactRepository.deleteAll();
                aiAnalysisRepository.deleteAll();
                rescueResponseRepository.deleteAll();
                incidentAuthorityRepository.deleteAll();
                emergencyRepository.deleteAll();
                vehicleRepository.deleteAll();
                authorityRepository.deleteAll();
                nearbyServiceRepository.deleteAll();
                userRepository.deleteAll();

                // 1. Create primary test user
                String email = "loctest" + System.currentTimeMillis() + "@example.com";
                registerUser("Loc Test User", email, "9012345678");
                jwtToken = loginUser(email);

                // 2. Create another user for authorization tests
                String otherEmail = "other" + System.currentTimeMillis() + "@example.com";
                registerUser("Other User", otherEmail, "9112345678");
                otherUserJwtToken = loginUser(otherEmail);

                // 3. Create vehicles & emergencies
                var user = userRepository.findByEmail(email).orElseThrow();
                var vehicle = vehicleRepository.save(com.example.demo.entity.Vehicle.builder()
                                .owner(user)
                                .vehicleNumber("KA01AB1234")
                                .vehicleType("CAR")
                                .vehicleMake("Toyota")
                                .vehicleModel("Corolla")
                                .build());

                var emergency = emergencyRepository.save(Emergency.builder()
                                .user(user)
                                .vehicle(vehicle)
                                .emergencyType("COLLISION")
                                .description("Accident on main road")
                                .status("CREATED")
                                .build());
                emergencyId = emergency.getId();

                var otherUser = userRepository.findByEmail(otherEmail).orElseThrow();
                var otherVehicle = vehicleRepository.save(com.example.demo.entity.Vehicle.builder()
                                .owner(otherUser)
                                .vehicleNumber("KA01XY9999")
                                .vehicleType("CAR")
                                .vehicleMake("Honda")
                                .vehicleModel("Civic")
                                .build());

                var otherEmergency = emergencyRepository.save(Emergency.builder()
                                .user(otherUser)
                                .vehicle(otherVehicle)
                                .emergencyType("BREAKDOWN")
                                .description("Engine breakdown")
                                .status("CREATED")
                                .build());
                otherUserEmergencyId = otherEmergency.getId();

                // Mock geocoding provider defaults
                when(geocodingProvider.reverseGeocode(anyDouble(), anyDouble()))
                                .thenReturn("123 Main St, Test City");
        }

        private void registerUser(String name, String email, String phone) throws Exception {
                Map<String, String> request = new HashMap<>();
                request.put("fullName", name);
                request.put("email", email);
                request.put("phone", phone);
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

        @Test
        @DisplayName("1. Save valid emergency location saves coordinates and address")
        void saveLocation_validCoordinates_shouldSaveAndGeocode() throws Exception {
                EmergencyLocationRequest req = new EmergencyLocationRequest(12.9716, 77.5946);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.emergencyId").value(emergencyId))
                                .andExpect(jsonPath("$.latitude").value(12.9716))
                                .andExpect(jsonPath("$.longitude").value(77.5946))
                                .andExpect(jsonPath("$.formattedAddress").value("123 Main St, Test City"));

                var updated = emergencyRepository.findById(emergencyId).orElseThrow();
                assertEquals(12.9716, updated.getLatitude());
                assertEquals(77.5946, updated.getLongitude());
                assertEquals("123 Main St, Test City", updated.getFormattedAddress());
        }

        @Test
        @DisplayName("2. Get emergency location returns stored details")
        void getLocation_validAccess_shouldReturnLocation() throws Exception {
                var emergency = emergencyRepository.findById(emergencyId).orElseThrow();
                emergency.setLatitude(12.9716);
                emergency.setLongitude(77.5946);
                emergency.setFormattedAddress("Stored Address");
                emergency.setLocationCapturedAt(LocalDateTime.now());
                emergencyRepository.save(emergency);

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/location")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.emergencyId").value(emergencyId))
                                .andExpect(jsonPath("$.latitude").value(12.9716))
                                .andExpect(jsonPath("$.longitude").value(77.5946))
                                .andExpect(jsonPath("$.formattedAddress").value("Stored Address"));
        }

        @Test
        @DisplayName("3. Update emergency location updates coordinates and resets address")
        void updateLocation_shouldUpdateExistingLocation() throws Exception {
                // Save initial
                var emergency = emergencyRepository.findById(emergencyId).orElseThrow();
                emergency.setLatitude(12.9716);
                emergency.setLongitude(77.5946);
                emergency.setFormattedAddress("Old Address");
                emergencyRepository.save(emergency);

                when(geocodingProvider.reverseGeocode(13.0827, 80.2707)).thenReturn("New Address, Chennai");

                EmergencyLocationRequest updateRequest = new EmergencyLocationRequest(13.0827, 80.2707);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.latitude").value(13.0827))
                                .andExpect(jsonPath("$.longitude").value(80.2707))
                                .andExpect(jsonPath("$.formattedAddress").value("New Address, Chennai"));
        }

        @Test
        @DisplayName("4. Save location with invalid latitude returns 400 Bad Request")
        void saveLocation_invalidLatitude_shouldReturnBadRequest() throws Exception {
                EmergencyLocationRequest req = new EmergencyLocationRequest(95.0, 77.5946);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("5. Save location with invalid longitude returns 400 Bad Request")
        void saveLocation_invalidLongitude_shouldReturnBadRequest() throws Exception {
                EmergencyLocationRequest req = new EmergencyLocationRequest(12.9716, -200.0);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("6. Save location for missing emergency returns 404 Not Found")
        void saveLocation_missingEmergency_shouldReturnNotFound() throws Exception {
                EmergencyLocationRequest req = new EmergencyLocationRequest(12.9716, 77.5946);

                mockMvc.perform(post("/api/emergencies/8888/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("7. Save location for emergency belonging to another user returns 404 Not Found")
        void saveLocation_unauthorizedUser_shouldReturnForbiddenOrNotFound() throws Exception {
                EmergencyLocationRequest req = new EmergencyLocationRequest(12.9716, 77.5946);

                mockMvc.perform(post("/api/emergencies/" + otherUserEmergencyId + "/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isNotFound()); // returns Not Found for security obfuscation
                                                                   // consistent with project
        }

        @Test
        @DisplayName("8. Save location with null coordinates returns 400 Bad Request")
        void saveLocation_nullCoordinates_shouldReturnBadRequest() throws Exception {
                EmergencyLocationRequest req = new EmergencyLocationRequest(null, null);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("9. Save location triggers geocoding successfully")
        void geocodingProvider_success_shouldReturnAddress() throws Exception {
                when(geocodingProvider.reverseGeocode(12.0, 77.0)).thenReturn("Specific Geocoded Location Address");

                EmergencyLocationRequest req = new EmergencyLocationRequest(12.0, 77.0);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.formattedAddress").value("Specific Geocoded Location Address"));
        }

        @Test
        @DisplayName("10. Save location when geocoding fails maps address to null but saves coordinates")
        void geocodingProvider_failureNull_shouldStillSaveCoordinates() throws Exception {
                when(geocodingProvider.reverseGeocode(12.0, 77.0)).thenReturn(null);

                EmergencyLocationRequest req = new EmergencyLocationRequest(12.0, 77.0);

                mockMvc.perform(post("/api/emergencies/" + emergencyId + "/location")
                                .header("Authorization", jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.latitude").value(12.0))
                                .andExpect(jsonPath("$.longitude").value(77.0))
                                .andExpect(jsonPath("$.formattedAddress").isEmpty());
        }

        @Test
        @DisplayName("11. Get nearby authorities filters registered DB Police service category mapping")
        void getNearbyAuthorities_policeServiceMapped() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                // Save Authority Police at 2.0 km
                authorityRepository.save(createAuthority("City Police Station", "POLICE", 12.9800, 77.6000));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].name").value("City Police Station"))
                                .andExpect(jsonPath("$.nearbyAuthorities[0].serviceType").value("POLICE"));
        }

        @Test
        @DisplayName("12. Get nearby authorities filters Hospital service category mapping")
        void getNearbyAuthorities_hospitalServiceMapped() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"HOSPITAL\"]");

                authorityRepository.save(createAuthority("General Hospital", "HOSPITAL", 12.9700, 77.5900));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].name").value("General Hospital"))
                                .andExpect(jsonPath("$.nearbyAuthorities[0].serviceType").value("HOSPITAL"));
        }

        @Test
        @DisplayName("13. Get nearby authorities filters Fire Station service mapping")
        void getNearbyAuthorities_fireStationServiceMapped() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"FIRE_RESCUE\"]");

                authorityRepository.save(createAuthority("Central Fire Station", "FIRE", 12.9700, 77.5900));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].name").value("Central Fire Station"))
                                .andExpect(jsonPath("$.nearbyAuthorities[0].serviceType").value("FIRE_RESCUE"));
        }

        @Test
        @DisplayName("14. Get nearby authorities filters Ambulance service category mapping")
        void getNearbyAuthorities_ambulanceServiceMapped() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"AMBULANCE\"]");

                authorityRepository.save(createAuthority("Main EMS Ambulance", "AMBULANCE", 12.9700, 77.5900));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].name").value("Main EMS Ambulance"))
                                .andExpect(jsonPath("$.nearbyAuthorities[0].serviceType").value("AMBULANCE"));
        }

        @Test
        @DisplayName("15. Get nearby authorities filters Roadside Assistance/Mechanic service category mapping")
        void getNearbyAuthorities_roadsideAssistanceServiceMapped() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"ROADSIDE_ASSISTANCE\"]");

                nearbyServiceRepository.save(NearbyService.builder()
                                .serviceName("Quick Towing Mechanic")
                                .serviceType("MECHANIC")
                                .latitude(12.9800)
                                .longitude(77.6000)
                                .address("Avenue St")
                                .phone("+9199999888")
                                .availabilityStatus("AVAILABLE")
                                .build());

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].name").value("Quick Towing Mechanic"))
                                .andExpect(jsonPath("$.nearbyAuthorities[0].serviceType").value("ROADSIDE_ASSISTANCE"));
        }

        @Test
        @DisplayName("16. Get nearby authorities manages multiple recommended service types successfully")
        void getNearbyAuthorities_multipleRecommendationsFiltering() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\",\"HOSPITAL\"]");

                authorityRepository.save(createAuthority("Town Police", "POLICE", 12.9700, 77.5900));
                authorityRepository.save(createAuthority("City Hospital", "HOSPITAL", 12.9750, 77.5950));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.requiredServiceTypes.length()").value(2))
                                .andExpect(jsonPath("$.nearbyAuthorities.length()").value(2));
        }

        @Test
        @DisplayName("17. Get nearby authorities excludes categories NOT recommended by AI module")
        void getNearbyAuthorities_appliesAiRecommendationFiltersOnly() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]"); // Hospital not recommended

                authorityRepository.save(createAuthority("Town Police", "POLICE", 12.9700, 77.5900));
                authorityRepository.save(createAuthority("City Hospital", "HOSPITAL", 12.9750, 77.5950));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities.length()").value(1))
                                .andExpect(jsonPath("$.nearbyAuthorities[0].serviceType").value("POLICE"));
        }

        @Test
        @DisplayName("18. Get nearby authorities verifies Haversine distance computations")
        void getNearbyAuthorities_haversineDistanceMatches() throws Exception {
                // Emergency at (12.9716, 77.5946)
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                // St. Mark's Police Station at (12.9730, 77.6000) is ~0.61km away
                authorityRepository.save(createAuthority("St. Mark's Police", "POLICE", 12.9730, 77.6000));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].distanceKm").value(0.61));
        }

        @Test
        @DisplayName("19. Get nearby authorities returns sorted list from nearest to furthest")
        void getNearbyAuthorities_sortsByNearest() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                authorityRepository.save(createAuthority("Far Police Station", "POLICE", 12.9900, 77.6100)); // ~2.6km
                authorityRepository.save(createAuthority("Near Police Station", "POLICE", 12.9730, 77.6000)); // ~0.6km

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].name").value("Near Police Station"))
                                .andExpect(jsonPath("$.nearbyAuthorities[1].name").value("Far Police Station"));
        }

        @Test
        @DisplayName("20. Get nearby authorities with radius > 50km returns 400 Bad Request")
        void getNearbyAuthorities_invalidRadius_shouldReturnBadRequest() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken)
                                .param("radiusKm", "60"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("21. Get nearby authorities returns empty list when no services match")
        void getNearbyAuthorities_emptyResults() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                // Police station out of radius (e.g., at coordinates 15.0, 78.0)
                authorityRepository.save(createAuthority("Distant Police", "POLICE", 15.0, 78.0));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities.length()").value(0));
        }

        @Test
        @DisplayName("22. Get nearby authorities fails external source gracefully returning DB matches and a warning header")
        void getNearbyAuthorities_externalPlacesApiTimeout_shouldStillReturnDbResultsAndWarning() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                authorityRepository.save(createAuthority("Local DB Police", "POLICE", 12.9720, 77.5950));

                // Mock external OSM places provider to throw a Timeout Exception
                when(nearbyPlacesProvider.searchNearby(anyDouble(), anyDouble(), anyString(), anyDouble()))
                                .thenThrow(new RuntimeException("OSM Timeout Connection Error"));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities.length()").value(1))
                                .andExpect(jsonPath("$.nearbyAuthorities[0].name").value("Local DB Police"))
                                .andExpect(
                                                jsonPath("$.warnings[0]").value(
                                                                "Failed to query external listings for service type: POLICE"));
        }

        @Test
        @DisplayName("23. Get nearby authorities handles HTTP 500 error from external providers fallback to database authorities")
        void getNearbyAuthorities_externalPlacesApiHttpError_shouldStillReturnDbResultsAndWarning() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                authorityRepository.save(createAuthority("DB Police Station", "POLICE", 12.9720, 77.5950));

                when(nearbyPlacesProvider.searchNearby(anyDouble(), anyDouble(), anyString(), anyDouble()))
                                .thenThrow(new RuntimeException("API Server Return 500 Internal Server error"));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities.length()").value(1))
                                .andExpect(jsonPath("$.warnings.length()").value(1));
        }

        @Test
        @DisplayName("24. Get nearby authorities handles partial query failure of external providers when multiple recommendations exist")
        void getNearbyAuthorities_partialExternalCategoriesFailure() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\",\"HOSPITAL\"]");

                // Mock POLICE to succeed but HOSPITAL search to fail
                when(nearbyPlacesProvider.searchNearby(anyDouble(), anyDouble(), eq("POLICE"), anyDouble()))
                                .thenReturn(
                                                List.of(new NearbyPlace("External Police", "POLICE", "+91100", "OSM Rd",
                                                                12.9720, 77.5950)));
                when(nearbyPlacesProvider.searchNearby(anyDouble(), anyDouble(), eq("HOSPITAL"), anyDouble()))
                                .thenThrow(new RuntimeException("OSM internal error"));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].name").value("External Police"))
                                .andExpect(jsonPath("$.warnings[0]")
                                                .value("Failed to query external listings for service type: HOSPITAL"));
        }

        @Test
        @DisplayName("25. Get nearby authorities result sets callAvailable to false if phone is null/empty")
        void getNearbyAuthorities_omitsDialerUrlIfNoPhone() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                var policeNoPhone = createAuthority("No Phone Station", "POLICE", 12.9720, 77.5950);
                policeNoPhone.setPhone(null);
                authorityRepository.save(policeNoPhone);

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].phone").isEmpty())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].callAvailable").value(false));
        }

        @Test
        @DisplayName("26. Get nearby authorities responses include custom Google Maps navigation URL")
        void getNearbyAuthorities_navigationUrlContainsCoordinates() throws Exception {
                setupEmergencyLocation(12.9716, 77.5946);
                saveAiAnalysis("[\"POLICE\"]");

                authorityRepository.save(createAuthority("Town Police", "POLICE", 12.9730, 77.6000));

                mockMvc.perform(get("/api/emergencies/" + emergencyId + "/nearby-authorities")
                                .header("Authorization", jwtToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nearbyAuthorities[0].navigationUrl")
                                                .value("https://www.google.com/maps/dir/?api=1&destination=12.973000,77.600000"));
        }

        // Helper setup methods
        private void setupEmergencyLocation(double latitude, double longitude) {
                var emergency = emergencyRepository.findById(emergencyId).orElseThrow();
                emergency.setLatitude(latitude);
                emergency.setLongitude(longitude);
                emergency.setFormattedAddress("Emergency Place Address");
                emergency.setLocationCapturedAt(LocalDateTime.now());
                emergencyRepository.save(emergency);
        }

        private void saveAiAnalysis(String recommendedServicesJson) {
                aiAnalysisRepository.save(AiAnalysis.builder()
                                .emergencyId(emergencyId)
                                .status("COMPLETED")
                                .incidentDetected(true)
                                .severity("HIGH")
                                .severityScore(100.0)
                                .confidenceScore(100.0)
                                .recommendedServices(recommendedServicesJson)
                                .incidentTypes("[\"ACCIDENT\"]")
                                .hazards("[]")
                                .modalitiesUsed("IMAGE")
                                .evidenceCount(1)
                                .analyzedAt(LocalDateTime.now())
                                .build());
        }

        private Authority createAuthority(String name, String type, double lat, double lon) {
                return Authority.builder()
                                .name(name)
                                .authorityType(type)
                                .latitude(lat)
                                .longitude(lon)
                                .address("Test Road")
                                .phone("+91111222")
                                .email("auth@test.com")
                                .active(true)
                                .build();
        }
}
