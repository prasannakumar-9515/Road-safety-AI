package com.example.demo.service;

import com.example.demo.entity.IncidentAuthority;
import java.util.List;

public interface IncidentAuthorityService {
    IncidentAuthority create(IncidentAuthority entity);
    IncidentAuthority getById(Long id);
    List<IncidentAuthority> getAll();
    IncidentAuthority update(Long id, IncidentAuthority entity);
    void delete(Long id);
}
