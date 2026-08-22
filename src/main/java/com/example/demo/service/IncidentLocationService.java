package com.example.demo.service;

import com.example.demo.entity.IncidentLocation;
import java.util.List;

public interface IncidentLocationService {
    IncidentLocation create(IncidentLocation entity);
    IncidentLocation getById(Long id);
    List<IncidentLocation> getAll();
    IncidentLocation update(Long id, IncidentLocation entity);
    void delete(Long id);
}
