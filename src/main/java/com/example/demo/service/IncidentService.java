package com.example.demo.service;

import com.example.demo.entity.Incident;
import java.util.List;

public interface IncidentService {
    Incident create(Incident entity);
    Incident getById(Long id);
    List<Incident> getAll();
    Incident update(Long id, Incident entity);
    void delete(Long id);
}
