
package com.example.demo.repository;

import com.example.demo.entity.Emergency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmergencyRepository extends JpaRepository<Emergency, Long> {

    List<Emergency> findByUserEmail(String email);

    @org.springframework.data.jpa.repository.Query("SELECT e.user.email FROM Emergency e WHERE e.id = :id")
    Optional<String> findUserEmailById(@org.springframework.data.repository.query.Param("id") Long id);
}