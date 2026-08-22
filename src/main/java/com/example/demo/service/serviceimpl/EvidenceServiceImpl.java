package com.example.demo.service.serviceimpl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.demo.dto.EvidenceResponse;
import com.example.demo.entity.Evidence;
import com.example.demo.entity.Emergency;
import com.example.demo.repository.EmergencyRepository;
import com.example.demo.repository.EvidenceRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EvidenceService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class EvidenceServiceImpl implements EvidenceService {

    private final EvidenceRepository evidenceRepository;
    private final EmergencyRepository emergencyRepository;
    private final UserRepository userRepository;
    private final Cloudinary cloudinary;

    public EvidenceServiceImpl(
            EvidenceRepository evidenceRepository,
            EmergencyRepository emergencyRepository,
            UserRepository userRepository,
            Cloudinary cloudinary) {

        this.evidenceRepository = evidenceRepository;
        this.emergencyRepository = emergencyRepository;
        this.userRepository = userRepository;
        this.cloudinary = cloudinary;
    }

    @Override
    public EvidenceResponse uploadEvidence(
            String userEmail,
            Long emergencyId,
            MultipartFile file) {

        // 1. Find logged-in user
        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "User not found: " + userEmail));

        // 2. Find emergency
        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Emergency not found with ID: " + emergencyId));

        // 3. Make sure emergency belongs to logged-in user
        if (!emergency.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException(
                    "Emergency not found with ID: " + emergencyId);
        }

        // 4. Validate file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        try {

            // 5. Upload file to Cloudinary
            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "road-safety-guardian/evidence",
                            "resource_type", "auto"
                    )
            );

            String fileUrl = uploadResult.get("secure_url").toString();
            String publicId = uploadResult.get("public_id").toString();

            String fileType = file.getContentType();

            // 6. Save evidence information in MySQL
            Evidence evidence = Evidence.builder()
                    .emergencyId(emergencyId)
                    .uploadedBy(user.getId())
                    .fileUrl(fileUrl)
                    .publicId(publicId)
                    .fileType(fileType)
                    .build();

            Evidence saved = evidenceRepository.save(evidence);

            return mapToResponse(saved);

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to upload file to Cloudinary", e);
        }
    }

    @Override
    public List<EvidenceResponse> getEvidenceByEmergency(
            String userEmail,
            Long emergencyId) {

        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "User not found: " + userEmail));

        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Emergency not found with ID: " + emergencyId));

        // Check ownership
        if (!emergency.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException(
                    "Emergency not found with ID: " + emergencyId);
        }

        return evidenceRepository
                .findByEmergencyId(emergencyId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private EvidenceResponse mapToResponse(Evidence evidence) {

        return EvidenceResponse.builder()
                .id(evidence.getId())
                .emergencyId(evidence.getEmergencyId())
                .uploadedBy(evidence.getUploadedBy())
                .fileUrl(evidence.getFileUrl())
                .publicId(evidence.getPublicId())
                .fileType(evidence.getFileType())
                .createdAt(evidence.getCreatedAt())
                .build();
    }
}