package com.example.demo.service.serviceimpl;

import com.example.demo.entity.IncidentAuthority;
import com.example.demo.repository.IncidentAuthorityRepository;
import com.example.demo.service.IncidentAuthorityService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class IncidentAuthorityServiceImpl implements IncidentAuthorityService {

    private final IncidentAuthorityRepository repository;

    public IncidentAuthorityServiceImpl(IncidentAuthorityRepository repository) {
        this.repository = repository;
    }

    @Override
    public IncidentAuthority create(IncidentAuthority entity) {
        return repository.save(entity);
    }

    @Override
    public IncidentAuthority getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("IncidentAuthority not found: " + id));
    }

    @Override
    public List<IncidentAuthority> getAll() {
        return repository.findAll();
    }

    @Override
    public IncidentAuthority update(Long id, IncidentAuthority entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("IncidentAuthority not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("IncidentAuthority not found: " + id);
        }
        repository.deleteById(id);
    }
}
