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
class RoadsafetyBackend2ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
    }

    @Test
    @DisplayName("Complete Authentication & API Protection Flow Test")
    void testAuthenticationAndSecurityFlow() throws Exception {
        String testEmail = "testuser" + System.currentTimeMillis() + "@example.com";
        String testPhone = "99" + (System.currentTimeMillis() % 100000000);
        String testPassword = "Password123!";

        // 1. Register User
        Map<String, String> registerReq = new HashMap<>();
        registerReq.put("fullName", "John Safety");
        registerReq.put("email", testEmail);
        registerReq.put("phone", testPhone);
        registerReq.put("password", testPassword);
        registerReq.put("role", "VEHICLE_OWNER");

        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value(testEmail))
                .andReturn();

        String responseStr = registerResult.getResponse().getContentAsString();
        Map<?, ?> regResponseMap = objectMapper.readValue(responseStr, Map.class);
        String regToken = (String) regResponseMap.get("token");

        // 2. Login with Valid Credentials
        Map<String, String> loginReq = new HashMap<>();
        loginReq.put("email", testEmail);
        loginReq.put("password", testPassword);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value(testEmail))
                .andReturn();

        String loginResponseStr = loginResult.getResponse().getContentAsString();
        Map<?, ?> loginResponseMap = objectMapper.readValue(loginResponseStr, Map.class);
        String jwtToken = (String) loginResponseMap.get("token");

        // 3. Login with Invalid Password
        Map<String, String> badLoginReq = new HashMap<>();
        badLoginReq.put("email", testEmail);
        badLoginReq.put("password", "WrongPassword!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badLoginReq)))
                .andExpect(status().isBadRequest());

        // 4. Access Protected Endpoint Without Token (Forbidden / Unauthorized)
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());

        // 5. Access Protected Endpoint With Valid JWT Token (Success 200 OK)
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("User Profile View and Update Flow Test")
    void testUserProfileFlow() throws Exception {
        String testEmail = "profileuser" + System.currentTimeMillis() + "@example.com";
        String testPhone = "88" + (System.currentTimeMillis() % 100000000);
        String testPassword = "Password123!";

        // 1. Register User
        Map<String, String> registerReq = new HashMap<>();
        registerReq.put("fullName", "Jane Doe");
        registerReq.put("email", testEmail);
        registerReq.put("phone", testPhone);
        registerReq.put("password", testPassword);
        registerReq.put("bloodGroup", "O+");
        registerReq.put("medicalInfo", "No known allergies");
        registerReq.put("preferredLanguage", "EN");

        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseStr = registerResult.getResponse().getContentAsString();
        Map<?, ?> regResponseMap = objectMapper.readValue(responseStr, Map.class);
        String jwtToken = (String) regResponseMap.get("token");

        // 2. Access Profile Without Token (Expect 403 Forbidden)
        mockMvc.perform(get("/api/users/profile"))
                .andExpect(status().isForbidden());

        // 3. View Profile With JWT Token (Expect 200 OK)
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Jane Doe"))
                .andExpect(jsonPath("$.email").value(testEmail))
                .andExpect(jsonPath("$.bloodGroup").value("O+"))
                .andExpect(jsonPath("$.medicalInfo").value("No known allergies"));

        // 4. Update Personal and Medical Information
        Map<String, String> updateReq = new HashMap<>();
        updateReq.put("fullName", "Jane Smith-Doe");
        updateReq.put("phone", testPhone);
        updateReq.put("bloodGroup", "AB+");
        updateReq.put("medicalInfo", "Diabetic, allergic to penicillin");
        updateReq.put("preferredLanguage", "HI");

        mockMvc.perform(put("/api/users/profile")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Jane Smith-Doe"))
                .andExpect(jsonPath("$.bloodGroup").value("AB+"))
                .andExpect(jsonPath("$.medicalInfo").value("Diabetic, allergic to penicillin"))
                .andExpect(jsonPath("$.preferredLanguage").value("HI"));

        // 5. Verify Updated Profile via GET
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Jane Smith-Doe"))
                .andExpect(jsonPath("$.bloodGroup").value("AB+"))
                .andExpect(jsonPath("$.medicalInfo").value("Diabetic, allergic to penicillin"));
    }

    @Test
    @DisplayName("Vehicle Registration and Management Flow Test")
    void testVehicleRegistrationFlow() throws Exception {
        String testEmail = "vehicleuser" + System.currentTimeMillis() + "@example.com";
        String testPhone = "77" + (System.currentTimeMillis() % 100000000);
        String testPassword = "Password123!";
        String vehicleNo = "KA" + (10 + (int)(Math.random() * 89)) + "AB" + (1000 + (int)(Math.random() * 8999));

        // 1. Register User
        Map<String, String> registerReq = new HashMap<>();
        registerReq.put("fullName", "Alex Rider");
        registerReq.put("email", testEmail);
        registerReq.put("phone", testPhone);
        registerReq.put("password", testPassword);

        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseStr = registerResult.getResponse().getContentAsString();
        Map<?, ?> regResponseMap = objectMapper.readValue(responseStr, Map.class);
        String jwtToken = (String) regResponseMap.get("token");

        // 2. Register Vehicle Without Token (Expect 403 Forbidden)
        Map<String, Object> vehicleReq = new HashMap<>();
        vehicleReq.put("vehicleNumber", vehicleNo);
        vehicleReq.put("vehicleType", "CAR");
        vehicleReq.put("vehicleModel", "Model S");
        vehicleReq.put("vehicleMake", "Tesla");
        vehicleReq.put("registrationDate", LocalDate.now().toString());

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleReq)))
                .andExpect(status().isForbidden());

        // 3. Register Vehicle With JWT Token (Expect 201 Created)
        MvcResult vehicleRegResult = mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.vehicleNumber").value(vehicleNo))
                .andExpect(jsonPath("$.vehicleType").value("CAR"))
                .andExpect(jsonPath("$.vehicleModel").value("Model S"))
                .andExpect(jsonPath("$.vehicleMake").value("Tesla"))
                .andReturn();

        Map<?, ?> vehicleResMap = objectMapper.readValue(vehicleRegResult.getResponse().getContentAsString(), Map.class);
        Number vehicleIdNum = (Number) vehicleResMap.get("id");
        Long vehicleId = vehicleIdNum.longValue();

        // 4. Register Duplicate Vehicle Number (Expect 400 Bad Request)
        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleReq)))
                .andExpect(status().isBadRequest());

        // 5. Get User's Vehicles (Expect 200 OK with 1 vehicle)
        mockMvc.perform(get("/api/vehicles")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicleNumber").value(vehicleNo));

        // 6. Get Vehicle By ID (Expect 200 OK)
        mockMvc.perform(get("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleNumber").value(vehicleNo));

        // 7. Update Vehicle (Expect 200 OK)
        Map<String, Object> updateVehicleReq = new HashMap<>();
        updateVehicleReq.put("vehicleNumber", vehicleNo);
        updateVehicleReq.put("vehicleType", "SUV");
        updateVehicleReq.put("brand", "Tesla");
        updateVehicleReq.put("model", "Model X");

        mockMvc.perform(put("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateVehicleReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleType").value("SUV"))
                .andExpect(jsonPath("$.vehicleModel").value("Model X"));

        // 8. Get Vehicle Again to Verify Update
        mockMvc.perform(get("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleType").value("SUV"))
                .andExpect(jsonPath("$.vehicleModel").value("Model X"));

        // 9. Delete Vehicle By ID (Expect 204 No Content)
        mockMvc.perform(delete("/api/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());

        // 10. Verify Deletion
        mockMvc.perform(get("/api/vehicles")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }


    @Test
    @DisplayName("Vehicle Registration with Brand and Model JSON Fields Test")
    void testVehicleRegistrationWithBrandAndModel() throws Exception {
        String testEmail = "branduser" + System.currentTimeMillis() + "@example.com";
        String testPhone = "66" + (System.currentTimeMillis() % 100000000);
        String testPassword = "Password123!";
        String vehicleNo = "MH" + (10 + (int)(Math.random() * 89)) + "CD" + (1000 + (int)(Math.random() * 8999));

        Map<String, String> registerReq = new HashMap<>();
        registerReq.put("fullName", "Brand Test");
        registerReq.put("email", testEmail);
        registerReq.put("phone", testPhone);
        registerReq.put("password", testPassword);

        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseStr = registerResult.getResponse().getContentAsString();
        Map<?, ?> regResponseMap = objectMapper.readValue(responseStr, Map.class);
        String jwtToken = (String) regResponseMap.get("token");

        // Payload using 'brand' and 'model' keys instead of 'vehicleMake' and 'vehicleModel'
        Map<String, Object> vehicleReq = new HashMap<>();
        vehicleReq.put("vehicleNumber", vehicleNo);
        vehicleReq.put("vehicleType", "CAR");
        vehicleReq.put("brand", "Hyundai");
        vehicleReq.put("model", "Creta");

        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vehicleMake").value("Hyundai"))
                .andExpect(jsonPath("$.vehicleModel").value("Creta"))
                .andExpect(jsonPath("$.brand").value("Hyundai"))
                .andExpect(jsonPath("$.model").value("Creta"));
    }
}

