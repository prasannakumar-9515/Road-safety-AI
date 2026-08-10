package com.example.demo.service.serviceimpl;

import com.example.demo.entity.Incident;
import com.example.demo.repository.IncidentRepository;
import com.example.demo.service.IncidentService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository repository;

    public IncidentServiceImpl(IncidentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Incident create(Incident entity) {
        return repository.save(entity);
    }

    @Override
    public Incident getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Incident not found: " + id));
    }

    @Override
    public List<Incident> getAll() {
        return repository.findAll();
    }

    @Override
    public Incident update(Long id, Incident entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Incident not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Incident not found: " + id);
        }
        repository.deleteById(id);
    }
}
