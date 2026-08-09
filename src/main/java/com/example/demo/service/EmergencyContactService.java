package com.example.demo.service;

import com.example.demo.entity.EmergencyContact;
import java.util.List;

public interface EmergencyContactService {
    EmergencyContact create(EmergencyContact entity);
    EmergencyContact getById(Long id);
    List<EmergencyContact> getAll();
    EmergencyContact update(Long id, EmergencyContact entity);
    void delete(Long id);
}
