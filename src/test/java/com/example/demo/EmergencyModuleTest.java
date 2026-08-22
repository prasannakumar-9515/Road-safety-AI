package com.example.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class EmergencyModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String registerUserAndGetToken(String email, String phone) throws Exception {
        Map<String, String> regRequest = new HashMap<>();
        regRequest.put("fullName", "Emergency User");
        regRequest.put("email", email);
        regRequest.put("phone", phone);
        regRequest.put("password", "Password123!");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        return (String) resp.get("token");
    }

    private Long registerVehicleAndGetId(String token, String vehicleNo) throws Exception {
        Map<String, Object> req = new HashMap<>();
        req.put("vehicleNumber", vehicleNo);
        req.put("vehicleType", "CAR");

        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        return ((Number) resp.get("id")).longValue();
    }

    @Test
    @DisplayName("Emergency 1: Create Emergency")
    void testCreateEmergency() throws Exception {
        String token = registerUserAndGetToken("emg1" + System.currentTimeMillis() + "@example.com",
                "41" + (System.currentTimeMillis() % 100000000));
        Long vehicleId = registerVehicleAndGetId(token, "EMG" + (1000 + (int)(Math.random() * 8999)));

        Map<String, Object> emergencyReq = new HashMap<>();
        emergencyReq.put("vehicleId", vehicleId);
        emergencyReq.put("emergencyType", "ACCIDENT");
        emergencyReq.put("description", "Vehicle collision at highway exit");
        emergencyReq.put("latitude", 12.9716);
        emergencyReq.put("longitude", 77.5946);

        mockMvc.perform(post("/api/emergencies")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emergencyReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.emergencyType").value("ACCIDENT"))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.vehicleId").value(vehicleId));
    }

    @Test
    @DisplayName("Emergency 2: Get User's Emergencies")
    void testGetMyEmergencies() throws Exception {
        String token = registerUserAndGetToken("emg2" + System.currentTimeMillis() + "@example.com",
                "42" + (System.currentTimeMillis() % 100000000));
        Long vehicleId = registerVehicleAndGetId(token, "EMG" + (1000 + (int)(Math.random() * 8999)));

        Map<String, Object> emergencyReq = new HashMap<>();
        emergencyReq.put("vehicleId", vehicleId);
        emergencyReq.put("emergencyType", "MEDICAL");

        mockMvc.perform(post("/api/emergencies")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emergencyReq)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/emergencies")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].emergencyType").value("MEDICAL"));
    }

    @Test
    @DisplayName("Emergency 3: Get Emergency By ID")
    void testGetEmergencyById() throws Exception {
        String token = registerUserAndGetToken("emg3" + System.currentTimeMillis() + "@example.com",
                "43" + (System.currentTimeMillis() % 100000000));
        Long vehicleId = registerVehicleAndGetId(token, "EMG" + (1000 + (int)(Math.random() * 8999)));

        Map<String, Object> emergencyReq = new HashMap<>();
        emergencyReq.put("vehicleId", vehicleId);
        emergencyReq.put("emergencyType", "FIRE");

        MvcResult result = mockMvc.perform(post("/api/emergencies")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emergencyReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        Long emergencyId = ((Number) resp.get("id")).longValue();

        mockMvc.perform(get("/api/emergencies/" + emergencyId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(emergencyId))
                .andExpect(jsonPath("$.emergencyType").value("FIRE"));
    }

    @Test
    @DisplayName("Emergency 4: Unauthorized Emergency Access")
    void testUnauthorizedEmergencyAccess() throws Exception {
        String userAToken = registerUserAndGetToken("emgA" + System.currentTimeMillis() + "@example.com",
                "44" + (System.currentTimeMillis() % 100000000));
        String userBToken = registerUserAndGetToken("emgB" + System.currentTimeMillis() + "@example.com",
                "45" + (System.currentTimeMillis() % 100000000));

        Long vehicleId = registerVehicleAndGetId(userAToken, "EMG" + (1000 + (int)(Math.random() * 8999)));

        Map<String, Object> emergencyReq = new HashMap<>();
        emergencyReq.put("vehicleId", vehicleId);
        emergencyReq.put("emergencyType", "ACCIDENT");

        MvcResult result = mockMvc.perform(post("/api/emergencies")
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emergencyReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        Long emergencyId = ((Number) resp.get("id")).longValue();

        // User B tries to view User A's emergency
        mockMvc.perform(get("/api/emergencies/" + emergencyId)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Emergency 5: Non-existent Emergency")
    void testNonExistentEmergency() throws Exception {
        String token = registerUserAndGetToken("emg5" + System.currentTimeMillis() + "@example.com",
                "46" + (System.currentTimeMillis() % 100000000));

        mockMvc.perform(get("/api/emergencies/9999999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
