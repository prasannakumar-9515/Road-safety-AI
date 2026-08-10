package com.example.demo.service.serviceimpl;

import com.example.demo.entity.NearbyService;
import com.example.demo.repository.NearbyServiceRepository;
import com.example.demo.service.NearbyServiceService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NearbyServiceServiceImpl implements NearbyServiceService {

    private final NearbyServiceRepository repository;

    public NearbyServiceServiceImpl(NearbyServiceRepository repository) {
        this.repository = repository;
    }

    @Override
    public NearbyService create(NearbyService entity) {
        return repository.save(entity);
    }

    @Override
    public NearbyService getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("NearbyService not found: " + id));
    }

    @Override
    public List<NearbyService> getAll() {
        return repository.findAll();
    }

    @Override
    public NearbyService update(Long id, NearbyService entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("NearbyService not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("NearbyService not found: " + id);
        }
        repository.deleteById(id);
    }
}
