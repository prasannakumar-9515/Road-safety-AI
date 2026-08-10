package com.example.demo;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class EvidenceModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private Cloudinary cloudinary;

    private Uploader mockUploader;

    @BeforeEach
    void setUp() throws Exception {
        mockUploader = mock(Uploader.class);
        when(cloudinary.uploader()).thenReturn(mockUploader);
        Map<String, Object> uploadResult = new HashMap<>();
        uploadResult.put("secure_url", "https://res.cloudinary.com/test/image/upload/v12345/evidence.jpg");
        uploadResult.put("public_id", "road-safety-guardian/evidence/test_public_id");
        when(mockUploader.upload(any(byte[].class), anyMap())).thenReturn(uploadResult);
    }

    private String registerUserAndGetToken(String email, String phone) throws Exception {
        Map<String, String> regRequest = new HashMap<>();
        regRequest.put("fullName", "Evidence Test User");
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

    private Long createVehicleAndEmergency(String token) throws Exception {
        Map<String, Object> vReq = new HashMap<>();
        vReq.put("vehicleNumber", "EVD" + (1000 + (int)(Math.random() * 8999)));
        vReq.put("vehicleType", "CAR");

        MvcResult vRes = mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long vehicleId = ((Number) objectMapper.readValue(vRes.getResponse().getContentAsString(), Map.class).get("id")).longValue();

        Map<String, Object> eReq = new HashMap<>();
        eReq.put("vehicleId", vehicleId);
        eReq.put("emergencyType", "ACCIDENT");

        MvcResult eRes = mockMvc.perform(post("/api/emergencies")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eReq)))
                .andExpect(status().isCreated())
                .andReturn();

        return ((Number) objectMapper.readValue(eRes.getResponse().getContentAsString(), Map.class).get("id")).longValue();
    }

    @Test
    @DisplayName("Evidence 1: Upload Evidence Success")
    void testUploadEvidence() throws Exception {
        String token = registerUserAndGetToken("evd1" + System.currentTimeMillis() + "@example.com",
                "51" + (System.currentTimeMillis() % 100000000));
        Long emergencyId = createVehicleAndEmergency(token);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "dashcam.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "fake image content".getBytes()
        );

        mockMvc.perform(multipart("/api/evidence/" + emergencyId)
                        .file(file)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.emergencyId").value(emergencyId))
                .andExpect(jsonPath("$.fileUrl").value("https://res.cloudinary.com/test/image/upload/v12345/evidence.jpg"))
                .andExpect(jsonPath("$.publicId").value("road-safety-guardian/evidence/test_public_id"));
    }

    @Test
    @DisplayName("Evidence 2: Retrieve Evidence")
    void testRetrieveEvidence() throws Exception {
        String token = registerUserAndGetToken("evd2" + System.currentTimeMillis() + "@example.com",
                "52" + (System.currentTimeMillis() % 100000000));
        Long emergencyId = createVehicleAndEmergency(token);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "photo.png",
                MediaType.IMAGE_PNG_VALUE,
                "photo content".getBytes()
        );

        mockMvc.perform(multipart("/api/evidence/" + emergencyId)
                        .file(file)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/evidence/" + emergencyId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].emergencyId").value(emergencyId))
                .andExpect(jsonPath("$[0].fileUrl").exists());
    }

    @Test
    @DisplayName("Evidence 3: Missing File")
    void testMissingFile() throws Exception {
        String token = registerUserAndGetToken("evd3" + System.currentTimeMillis() + "@example.com",
                "53" + (System.currentTimeMillis() % 100000000));
        Long emergencyId = createVehicleAndEmergency(token);

        // 1. Missing file parameter completely
        mockMvc.perform(multipart("/api/evidence/" + emergencyId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        // 2. Empty file uploaded
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "",
                "",
                new byte[0]
        );

        mockMvc.perform(multipart("/api/evidence/" + emergencyId)
                        .file(emptyFile)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Evidence 4: Invalid Emergency ID")
    void testInvalidEmergencyId() throws Exception {
        String token = registerUserAndGetToken("evd4" + System.currentTimeMillis() + "@example.com",
                "54" + (System.currentTimeMillis() % 100000000));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test content".getBytes()
        );

        mockMvc.perform(multipart("/api/evidence/9999999")
                        .file(file)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Evidence 5: Evidence Belonging to Another User")
    void testEvidenceBelongingToAnotherUser() throws Exception {
        String userAToken = registerUserAndGetToken("evdA" + System.currentTimeMillis() + "@example.com",
                "55" + (System.currentTimeMillis() % 100000000));
        String userBToken = registerUserAndGetToken("evdB" + System.currentTimeMillis() + "@example.com",
                "56" + (System.currentTimeMillis() % 100000000));

        Long userAEmergencyId = createVehicleAndEmergency(userAToken);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test content".getBytes()
        );

        // User B attempts to upload evidence for User A's emergency
        mockMvc.perform(multipart("/api/evidence/" + userAEmergencyId)
                        .file(file)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isNotFound());
    }
}
