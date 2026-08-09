package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="incident_evidence")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IncidentEvidence {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="incident_id", nullable=false)
    private Incident incident;

    @Column(nullable=false, length=1000)
    private String fileUrl;

    @Column(nullable=false, length=20)
    private String fileType; // IMAGE, VIDEO, AUDIO

    @Column(length=255)
    private String fileName;

    private Long uploadedBy;
    private LocalDateTime uploadedAt;

    @PrePersist
    void prePersist() { uploadedAt = LocalDateTime.now(); }

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
