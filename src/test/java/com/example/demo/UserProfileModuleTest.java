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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UserProfileModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String registerUserAndGetToken(String email, String phone) throws Exception {
        Map<String, String> regRequest = new HashMap<>();
        regRequest.put("fullName", "Profile Test User");
        regRequest.put("email", email);
        regRequest.put("phone", phone);
        regRequest.put("password", "Password123!");
        regRequest.put("bloodGroup", "B+");
        regRequest.put("medicalInfo", "Asthma");
        regRequest.put("preferredLanguage", "EN");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        return (String) resp.get("token");
    }

    @Test
    @DisplayName("Profile 1: Get Authenticated User Profile")
    void testGetAuthenticatedUserProfile() throws Exception {
        String email = "getprof" + System.currentTimeMillis() + "@example.com";
        String phone = "21" + (System.currentTimeMillis() % 100000000);
        String token = registerUserAndGetToken(email, phone);

        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Profile Test User"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.bloodGroup").value("B+"))
                .andExpect(jsonPath("$.medicalInfo").value("Asthma"))
                .andExpect(jsonPath("$.preferredLanguage").value("EN"));
    }

    @Test
    @DisplayName("Profile 2: Update Profile")
    void testUpdateProfile() throws Exception {
        String email = "updprof" + System.currentTimeMillis() + "@example.com";
        String phone = "22" + (System.currentTimeMillis() % 100000000);
        String token = registerUserAndGetToken(email, phone);

        Map<String, String> updateRequest = new HashMap<>();
        updateRequest.put("fullName", "Updated Profile User");
        updateRequest.put("bloodGroup", "O-");
        updateRequest.put("medicalInfo", "None");
        updateRequest.put("preferredLanguage", "ES");

        mockMvc.perform(put("/api/users/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Updated Profile User"))
                .andExpect(jsonPath("$.bloodGroup").value("O-"))
                .andExpect(jsonPath("$.medicalInfo").value("None"))
                .andExpect(jsonPath("$.preferredLanguage").value("ES"));
    }

    @Test
    @DisplayName("Profile 3: Unauthorized Access")
    void testUnauthorizedAccessToProfile() throws Exception {
        mockMvc.perform(get("/api/users/profile"))
                .andExpect(status().isForbidden());

        Map<String, String> updateRequest = new HashMap<>();
        updateRequest.put("fullName", "Hacker");

        mockMvc.perform(put("/api/users/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden());
    }
}
