package com.example.demo.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvidenceResponse {

    private Long id;
    private Long emergencyId;
    private Long uploadedBy;
    private String fileUrl;
    private String publicId;
    private String fileType;
    private LocalDateTime createdAt;
}