package com.example.demo.repository;

import com.example.demo.entity.IncidentAuthority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IncidentAuthorityRepository extends JpaRepository<IncidentAuthority, Long> {
}
