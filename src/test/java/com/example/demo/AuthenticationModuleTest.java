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
public class AuthenticationModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Auth 1: User Registration Success")
    void testUserRegistrationSuccess() throws Exception {
        String email = "reg" + System.currentTimeMillis() + "@example.com";
        String phone = "11" + (System.currentTimeMillis() % 100000000);

        Map<String, String> request = new HashMap<>();
        request.put("fullName", "Register User");
        request.put("email", email);
        request.put("phone", phone);
        request.put("password", "Password123!");
        request.put("role", "VEHICLE_OWNER");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("VEHICLE_OWNER"));
    }

    @Test
    @DisplayName("Auth 2: User Login Success")
    void testUserLoginSuccess() throws Exception {
        String email = "login" + System.currentTimeMillis() + "@example.com";
        String phone = "12" + (System.currentTimeMillis() % 100000000);
        String password = "Password123!";

        Map<String, String> regRequest = new HashMap<>();
        regRequest.put("fullName", "Login User");
        regRequest.put("email", email);
        regRequest.put("phone", phone);
        regRequest.put("password", password);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regRequest)))
                .andExpect(status().isCreated());

        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", password);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    @DisplayName("Auth 3: JWT Authentication Success")
    void testJwtAuthenticationSuccess() throws Exception {
        String email = "jwt" + System.currentTimeMillis() + "@example.com";
        String phone = "13" + (System.currentTimeMillis() % 100000000);

        Map<String, String> regRequest = new HashMap<>();
        regRequest.put("fullName", "JWT User");
        regRequest.put("email", email);
        regRequest.put("phone", phone);
        regRequest.put("password", "Password123!");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        String token = (String) resp.get("token");

        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    @DisplayName("Auth 4: Invalid Credentials")
    void testInvalidCredentials() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "nonexistent" + System.currentTimeMillis() + "@example.com");
        loginRequest.put("password", "WrongPassword!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Auth 5: Missing JWT")
    void testMissingJwt() throws Exception {
        mockMvc.perform(get("/api/users/profile"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Auth 6: Invalid JWT")
    void testInvalidJwt() throws Exception {
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", "Bearer invalid.jwt.token.here"))
                .andExpect(status().isForbidden());
    }
}
