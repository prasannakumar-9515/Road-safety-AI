package com.example.demo.repository;

import com.example.demo.entity.RescueResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RescueResponseRepository extends JpaRepository<RescueResponse, Long> {
}
