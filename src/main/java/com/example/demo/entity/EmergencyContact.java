package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "emergency_contacts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyContact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 120)
    @jakarta.validation.constraints.NotBlank(message = "Name is required")
    private String name;

    @Column(length = 60)
    private String relationship;

    @Column(nullable = false, length = 30)
    @jakarta.validation.constraints.NotBlank(message = "Phone is required")
    private String phone;

    private Integer priority;
    @Builder.Default
    private Boolean active = true;
}
