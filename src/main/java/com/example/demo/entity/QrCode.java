package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="qr_codes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QrCode {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="vehicle_id", nullable=false, unique=true)
    private Vehicle vehicle;

    @Column(nullable=false, unique=true, length=255)
    private String qrToken;

    @Column(nullable=false, length=20)
    private String qrStatus; // ACTIVE, DISABLED, EXPIRED

    private LocalDateTime generatedAt;
    private LocalDateTime expiresAt;

    @PrePersist
    void prePersist() { generatedAt = LocalDateTime.now(); }

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
