package com.example.demo.repository;

import com.example.demo.entity.AiAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiAnalysisRepository extends JpaRepository<AiAnalysis, Long> {

    List<AiAnalysis> findByEmergencyId(Long emergencyId);

    Optional<AiAnalysis> findTopByEmergencyIdOrderByAnalyzedAtDesc(Long emergencyId);
}
