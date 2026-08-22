package com.example.demo.service.serviceimpl;

import com.example.demo.entity.IncidentType;
import com.example.demo.repository.IncidentTypeRepository;
import com.example.demo.service.IncidentTypeService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class IncidentTypeServiceImpl implements IncidentTypeService {

    private final IncidentTypeRepository repository;

    public IncidentTypeServiceImpl(IncidentTypeRepository repository) {
        this.repository = repository;
    }

    @Override
    public IncidentType create(IncidentType entity) {
        return repository.save(entity);
    }

    @Override
    public IncidentType getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("IncidentType not found: " + id));
    }

    @Override
    public List<IncidentType> getAll() {
        return repository.findAll();
    }

    @Override
    public IncidentType update(Long id, IncidentType entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("IncidentType not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("IncidentType not found: " + id);
        }
        repository.deleteById(id);
    }
}
