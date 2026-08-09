package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="incident_types")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IncidentType {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, length=60)
    private String name;

    @Column(columnDefinition="TEXT")
    private String description;

    private Integer priority;
    private Boolean active = true;
	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
