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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class VehicleModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String registerUserAndGetToken(String email, String phone) throws Exception {
        Map<String, String> regRequest = new HashMap<>();
        regRequest.put("fullName", "Vehicle Owner");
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

    @Test
    @DisplayName("Vehicle 1: Register Vehicle")
    void testRegisterVehicle() throws Exception {
        String token = registerUserAndGetToken("vowner1" + System.currentTimeMillis() + "@example.com",
                "31" + (System.currentTimeMillis() % 100000000));
        String vehicleNo = "KA" + (10 + (int)(Math.random() * 89)) + "XX" + (1000 + (int)(Math.random() * 8999));

        Map<String, Object> req = new HashMap<>();
        req.put("vehicleNumber", vehicleNo);
        req.put("vehicleType", "SEDAN");
        req.put("vehicleModel", "Civic");
        req.put("vehicleMake", "Honda");
        req.put("registrationDate", LocalDate.now().toString());

        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.vehicleNumber").value(vehicleNo))
                .andExpect(jsonPath("$.vehicleType").value("SEDAN"))
                .andExpect(jsonPath("$.vehicleModel").value("Civic"))
                .andExpect(jsonPath("$.vehicleMake").value("Honda"));
    }

    @Test
    @DisplayName("Vehicle 2: Get User's Vehicles")
    void testGetUserVehicles() throws Exception {
        String token = registerUserAndGetToken("vowner2" + System.currentTimeMillis() + "@example.com",
                "32" + (System.currentTimeMillis() % 100000000));
        String vehicleNo = "MH" + (10 + (int)(Math.random() * 89)) + "YY" + (1000 + (int)(Math.random() * 8999));

        Map<String, Object> req = new HashMap<>();
        req.put("vehicleNumber", vehicleNo);
        req.put("vehicleType", "SUV");

        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/vehicles")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicleNumber").value(vehicleNo));
    }

    @Test
    @DisplayName("Vehicle 3: Get Vehicle By ID")
    void testGetVehicleById() throws Exception {
        String token = registerUserAndGetToken("vowner3" + System.currentTimeMillis() + "@example.com",
                "33" + (System.currentTimeMillis() % 100000000));
        String vehicleNo = "DL" + (10 + (int)(Math.random() * 89)) + "ZZ" + (1000 + (int)(Math.random() * 8999));

        Map<String, Object> req = new HashMap<>();
        req.put("vehicleNumber", vehicleNo);
        req.put("vehicleType", "HATCHBACK");

        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        Long vehicleId = ((Number) resp.get("id")).longValue();

        mockMvc.perform(get("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(vehicleId))
                .andExpect(jsonPath("$.vehicleNumber").value(vehicleNo));
    }

    @Test
    @DisplayName("Vehicle 4: Update Vehicle")
    void testUpdateVehicle() throws Exception {
        String token = registerUserAndGetToken("vowner4" + System.currentTimeMillis() + "@example.com",
                "34" + (System.currentTimeMillis() % 100000000));
        String vehicleNo = "TN" + (10 + (int)(Math.random() * 89)) + "AA" + (1000 + (int)(Math.random() * 8999));

        Map<String, Object> req = new HashMap<>();
        req.put("vehicleNumber", vehicleNo);
        req.put("vehicleType", "SEDAN");
        req.put("vehicleModel", "City");
        req.put("vehicleMake", "Honda");

        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        Long vehicleId = ((Number) resp.get("id")).longValue();

        Map<String, Object> updateReq = new HashMap<>();
        updateReq.put("vehicleNumber", vehicleNo);
        updateReq.put("vehicleType", "ELECTRIC");
        updateReq.put("vehicleModel", "Ioniq 5");
        updateReq.put("vehicleMake", "Hyundai");

        mockMvc.perform(put("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleType").value("ELECTRIC"))
                .andExpect(jsonPath("$.vehicleModel").value("Ioniq 5"))
                .andExpect(jsonPath("$.vehicleMake").value("Hyundai"));
    }

    @Test
    @DisplayName("Vehicle 5: Delete Vehicle")
    void testDeleteVehicle() throws Exception {
        String token = registerUserAndGetToken("vowner5" + System.currentTimeMillis() + "@example.com",
                "35" + (System.currentTimeMillis() % 100000000));
        String vehicleNo = "UP" + (10 + (int)(Math.random() * 89)) + "BB" + (1000 + (int)(Math.random() * 8999));

        Map<String, Object> req = new HashMap<>();
        req.put("vehicleNumber", vehicleNo);
        req.put("vehicleType", "TRUCK");

        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        Long vehicleId = ((Number) resp.get("id")).longValue();

        mockMvc.perform(delete("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Vehicle 6: Duplicate Vehicle Number")
    void testDuplicateVehicleNumber() throws Exception {
        String token = registerUserAndGetToken("vowner6" + System.currentTimeMillis() + "@example.com",
                "36" + (System.currentTimeMillis() % 100000000));
        String vehicleNo = "AP" + (10 + (int)(Math.random() * 89)) + "CC" + (1000 + (int)(Math.random() * 8999));

        Map<String, Object> req = new HashMap<>();
        req.put("vehicleNumber", vehicleNo);
        req.put("vehicleType", "BUS");

        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());

        // Second registration with same vehicle number
        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Vehicle 7: Access Another User's Vehicle")
    void testAccessAnotherUsersVehicle() throws Exception {
        String userA = registerUserAndGetToken("vownerA" + System.currentTimeMillis() + "@example.com",
                "37" + (System.currentTimeMillis() % 100000000));
        String userB = registerUserAndGetToken("vownerB" + System.currentTimeMillis() + "@example.com",
                "38" + (System.currentTimeMillis() % 100000000));
        String vehicleNo = "KL" + (10 + (int)(Math.random() * 89)) + "DD" + (1000 + (int)(Math.random() * 8999));

        Map<String, Object> req = new HashMap<>();
        req.put("vehicleNumber", vehicleNo);
        req.put("vehicleType", "VAN");

        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + userA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        Long vehicleId = ((Number) resp.get("id")).longValue();

        // User B tries to access User A's vehicle
        mockMvc.perform(get("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + userB))
                .andExpect(status().isNotFound());
    }
}
