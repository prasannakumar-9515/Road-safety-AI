package com.example.demo.repository;

import com.example.demo.entity.RescueResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RescueResponseRepository extends JpaRepository<RescueResponse, Long> {
    List<RescueResponse> findByEmergencyId(Long emergencyId);

    Optional<RescueResponse> findByEmergencyIdAndAuthorityId(Long emergencyId, Long authorityId);

    List<RescueResponse> findByEmergencyIdAndAuthorityEmail(Long emergencyId, String email);

    Optional<RescueResponse> findByIdAndAuthorityEmail(Long id, String email);

    @org.springframework.data.jpa.repository.Query("SELECT r.authority.email FROM RescueResponse r WHERE r.id = :id")
    Optional<String> findAuthorityEmailById(@org.springframework.data.repository.query.Param("id") Long id);

    @org.springframework.data.jpa.repository.Query("SELECT r.emergency.user.email FROM RescueResponse r WHERE r.id = :id")
    Optional<String> findReporterEmailById(@org.springframework.data.repository.query.Param("id") Long id);

    @org.springframework.data.jpa.repository.Query("SELECT r.emergency.id FROM RescueResponse r WHERE r.id = :id")
    Optional<Long> findEmergencyIdById(@org.springframework.data.repository.query.Param("id") Long id);
}
