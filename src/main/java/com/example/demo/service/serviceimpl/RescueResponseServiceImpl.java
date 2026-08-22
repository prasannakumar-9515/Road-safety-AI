package com.example.demo.service.serviceimpl;

import com.example.demo.entity.RescueResponse;
import com.example.demo.repository.RescueResponseRepository;
import com.example.demo.service.RescueResponseService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RescueResponseServiceImpl implements RescueResponseService {

    private final RescueResponseRepository repository;

    public RescueResponseServiceImpl(RescueResponseRepository repository) {
        this.repository = repository;
    }

    @Override
    public RescueResponse create(RescueResponse entity) {
        return repository.save(entity);
    }

    @Override
    public RescueResponse getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("RescueResponse not found: " + id));
    }

    @Override
    public List<RescueResponse> getAll() {
        return repository.findAll();
    }

    @Override
    public RescueResponse update(Long id, RescueResponse entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("RescueResponse not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("RescueResponse not found: " + id);
        }
        repository.deleteById(id);
    }
}
