package com.example.demo.service;

import com.example.demo.entity.IncidentEvidence;
import java.util.List;

public interface IncidentEvidenceService {
    IncidentEvidence create(IncidentEvidence entity);
    IncidentEvidence getById(Long id);
    List<IncidentEvidence> getAll();
    IncidentEvidence update(Long id, IncidentEvidence entity);
    void delete(Long id);
}
