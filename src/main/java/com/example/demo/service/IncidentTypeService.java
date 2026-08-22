package com.example.demo.service;

import com.example.demo.entity.IncidentType;
import java.util.List;

public interface IncidentTypeService {
    IncidentType create(IncidentType entity);
    IncidentType getById(Long id);
    List<IncidentType> getAll();
    IncidentType update(Long id, IncidentType entity);
    void delete(Long id);
}
