package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="audit_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id")
    private User user;

    @Column(nullable=false, length=80)
    private String action;

    @Column(length=80)
    private String entityType;

    private Long entityId;

    @Column(length=100)
    private String ipAddress;

    private LocalDateTime timestamp;

    @Column(columnDefinition="TEXT")
    private String details;

    @PrePersist
    void prePersist() { if (timestamp == null) timestamp = LocalDateTime.now(); }

	public void setId(Long id2) {
		// TODO Auto-generated method stub
		
	}
}
