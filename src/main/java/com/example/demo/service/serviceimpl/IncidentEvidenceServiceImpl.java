package com.example.demo.service.serviceimpl;

import com.example.demo.entity.IncidentEvidence;
import com.example.demo.repository.IncidentEvidenceRepository;
import com.example.demo.service.IncidentEvidenceService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class IncidentEvidenceServiceImpl implements IncidentEvidenceService {

    private final IncidentEvidenceRepository repository;

    public IncidentEvidenceServiceImpl(IncidentEvidenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public IncidentEvidence create(IncidentEvidence entity) {
        return repository.save(entity);
    }

    @Override
    public IncidentEvidence getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("IncidentEvidence not found: " + id));
    }

    @Override
    public List<IncidentEvidence> getAll() {
        return repository.findAll();
    }

    @Override
    public IncidentEvidence update(Long id, IncidentEvidence entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("IncidentEvidence not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("IncidentEvidence not found: " + id);
        }
        repository.deleteById(id);
    }
}
