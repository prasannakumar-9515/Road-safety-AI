package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="nearby_services")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NearbyService {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=150)
    private String serviceName;

    @Column(nullable=false, length=40)
    private String serviceType; // HOSPITAL, POLICE, FIRE, AMBULANCE, MECHANIC, FUEL

    @Column(length=30)
    private String phone;

    private Double latitude;
    private Double longitude;

    @Column(length=500)
    private String address;

    @Column(length=30)
    private String availabilityStatus;

    private java.time.LocalDateTime lastUpdated;

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
