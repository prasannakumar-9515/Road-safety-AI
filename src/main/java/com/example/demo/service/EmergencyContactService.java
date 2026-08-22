package com.example.demo.service;

import com.example.demo.entity.EmergencyContact;
import java.util.List;

public interface EmergencyContactService {
    EmergencyContact create(String userEmail, EmergencyContact entity);

    EmergencyContact getById(String userEmail, Long id);

    List<EmergencyContact> getAll(String userEmail);

    EmergencyContact update(String userEmail, Long id, EmergencyContact entity);

    void delete(String userEmail, Long id);
}
