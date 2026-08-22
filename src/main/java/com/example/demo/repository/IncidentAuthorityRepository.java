package com.example.demo.repository;

import com.example.demo.entity.IncidentAuthority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentAuthorityRepository extends JpaRepository<IncidentAuthority, Long> {
    List<IncidentAuthority> findByEmergencyId(Long emergencyId);

    Optional<IncidentAuthority> findByEmergencyIdAndAuthorityId(Long emergencyId, Long authorityId);

    List<IncidentAuthority> findByAuthorityId(Long authorityId);

    Optional<IncidentAuthority> findByEmergencyIdAndAuthorityEmail(Long emergencyId, String email);
}
