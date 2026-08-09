package com.example.demo.repository;

import com.example.demo.entity.MaskedCommunication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaskedCommunicationRepository extends JpaRepository<MaskedCommunication, Long> {
}
