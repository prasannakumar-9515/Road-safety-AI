package com.example.demo.service.serviceimpl;

import com.example.demo.entity.IncidentLocation;
import com.example.demo.repository.IncidentLocationRepository;
import com.example.demo.service.IncidentLocationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentLocationServiceImpl implements IncidentLocationService {

   IncidentLocationRepository repository;

    @Override
    public IncidentLocation create(IncidentLocation entity) {
        return repository.save(entity);
    }

    @Override
    public IncidentLocation getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("IncidentLocation not found: " + id));
    }

    @Override
    public List<IncidentLocation> getAll() {
        return repository.findAll();
    }

    @Override
    public IncidentLocation update(Long id, IncidentLocation entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("IncidentLocation not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("IncidentLocation not found: " + id);
        }
        repository.deleteById(id);
    }
}
