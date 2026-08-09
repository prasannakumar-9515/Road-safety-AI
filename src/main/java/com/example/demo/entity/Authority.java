package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="authorities")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Authority {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=150)
    private String name;

    @Column(nullable=false, length=40)
    private String authorityType; // POLICE, AMBULANCE, FIRE, HOSPITAL, MECHANIC, RESCUE_TEAM

    @Column(length=30)
    private String phone;

    @Column(length=150)
    private String email;

    private Double latitude;
    private Double longitude;

    @Column(length=500)
    private String address;

    @Column(length=30)
    private String availabilityStatus;

    private Boolean active = true;

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
