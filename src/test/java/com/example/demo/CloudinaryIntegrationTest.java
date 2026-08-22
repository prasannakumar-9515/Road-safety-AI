package com.example.demo;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.example.demo.dto.EvidenceResponse;
import com.example.demo.entity.Emergency;
import com.example.demo.entity.User;
import com.example.demo.repository.EmergencyRepository;
import com.example.demo.repository.EvidenceRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.serviceimpl.EvidenceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CloudinaryIntegrationTest {

    @Mock
    private EvidenceRepository evidenceRepository;

    @Mock
    private EmergencyRepository emergencyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    @InjectMocks
    private EvidenceServiceImpl evidenceService;

    @BeforeEach
    void setUp() {
        when(cloudinary.uploader()).thenReturn(uploader);
    }

    @Test
    @DisplayName("Cloudinary 1: Verify Evidence Upload Integrates Correctly With Cloudinary")
    void testEvidenceUploadIntegratesWithCloudinary() throws IOException {
        String email = "clouduser@example.com";
        Long userId = 10L;
        Long emergencyId = 20L;

        User mockUser = User.builder().id(userId).email(email).fullName("Cloud User").build();
        Emergency mockEmergency = Emergency.builder().id(emergencyId).user(mockUser).build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(mockUser));
        when(emergencyRepository.findById(emergencyId)).thenReturn(Optional.of(mockEmergency));

        byte[] fileBytes = "test image binary data".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "test_evidence.png", "image/png", fileBytes);

        Map<String, Object> mockUploadResult = new HashMap<>();
        mockUploadResult.put("secure_url", "https://res.cloudinary.com/demo/image/upload/v12345/evidence_123.png");
        mockUploadResult.put("public_id", "road-safety-guardian/evidence/evidence_123");

        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(mockUploadResult);

        when(evidenceRepository.save(any())).thenAnswer(invocation -> {
            com.example.demo.entity.Evidence ev = invocation.getArgument(0);
            ev.setId(100L);
            return ev;
        });

        EvidenceResponse response = evidenceService.uploadEvidence(email, emergencyId, file);

        assertNotNull(response);
        assertEquals("https://res.cloudinary.com/demo/image/upload/v12345/evidence_123.png", response.getFileUrl());
        assertEquals("road-safety-guardian/evidence/evidence_123", response.getPublicId());

        ArgumentCaptor<Map<String, Object>> optionsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(uploader, times(1)).upload(eq(fileBytes), optionsCaptor.capture());

        Map<String, Object> capturedOptions = optionsCaptor.getValue();
        assertEquals("road-safety-guardian/evidence", capturedOptions.get("folder"));
        assertEquals("auto", capturedOptions.get("resource_type"));
    }
}
