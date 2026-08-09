package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=120)
    private String fullName;

    @Column(unique=true, length=150)
    private String email;

    @Column(unique=true, nullable=false, length=30)
    private String phone;

    @Column(nullable=false)
    private String passwordHash;

    @Column(nullable=false, length=40)
    private String role; // VEHICLE_OWNER, BYSTANDER, AUTHORITY, ADMIN

    @Column(length=10)
    private String bloodGroup;

    @Column(columnDefinition="TEXT")
    private String medicalInfo;

    @Column(length=10)
    private String preferredLanguage;

    @Column(nullable=false)
    private Boolean active = true;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }

    @PreUpdate
    void preUpdate() { updatedAt = LocalDateTime.now(); }

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
