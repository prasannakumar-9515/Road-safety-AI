package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="emergency_contacts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmergencyContact {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="user_id", nullable=false)
    private User user;

    @Column(nullable=false, length=120)
    private String name;

    @Column(length=60)
    private String relationship;

    @Column(nullable=false, length=30)
    private String phone;

    private Integer priority;
    private Boolean active = true;
	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
