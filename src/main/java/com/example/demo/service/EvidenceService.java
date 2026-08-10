package com.example.demo.service;

import com.example.demo.dto.EvidenceResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface EvidenceService {

    EvidenceResponse uploadEvidence(
            String userEmail,
            Long emergencyId,
            MultipartFile file
    );

    List<EvidenceResponse> getEvidenceByEmergency(
            String userEmail,
            Long emergencyId
    );
}