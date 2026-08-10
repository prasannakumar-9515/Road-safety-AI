package com.example.demo.service.serviceimpl;

import com.example.demo.entity.EmergencyContact;
import com.example.demo.repository.EmergencyContactRepository;
import com.example.demo.service.EmergencyContactService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmergencyContactServiceImpl implements EmergencyContactService {

    private final EmergencyContactRepository repository;

    public EmergencyContactServiceImpl(EmergencyContactRepository repository) {
        this.repository = repository;
    }

    @Override
    public EmergencyContact create(EmergencyContact entity) {
        return repository.save(entity);
    }

    @Override
    public EmergencyContact getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("EmergencyContact not found: " + id));
    }

    @Override
    public List<EmergencyContact> getAll() {
        return repository.findAll();
    }

    @Override
    public EmergencyContact update(Long id, EmergencyContact entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("EmergencyContact not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("EmergencyContact not found: " + id);
        }
        repository.deleteById(id);
    }
}
