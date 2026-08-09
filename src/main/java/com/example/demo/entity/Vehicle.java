package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name="vehicles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Vehicle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="user_id", nullable=false)
    private User owner;

    @Column(nullable=false, unique=true, length=30)
    private String vehicleNumber;

    @Column(nullable=false, length=40)
    private String vehicleType;

    @Column(length=80)
    private String vehicleModel;

    @Column(length=80)
    private String vehicleMake;

    private LocalDate registrationDate;
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() { createdAt = LocalDateTime.now(); }

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
