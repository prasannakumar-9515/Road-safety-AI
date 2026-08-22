package com.example.demo.repository;

import com.example.demo.entity.DeviceToken;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, Long> {

    List<DeviceToken> findByUserAndActiveTrue(User user);

    Optional<DeviceToken> findByToken(String token);

    List<DeviceToken> findByTokenAndActiveTrue(String token);
}
