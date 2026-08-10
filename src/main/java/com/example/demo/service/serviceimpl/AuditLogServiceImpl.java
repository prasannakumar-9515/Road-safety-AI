package com.example.demo.service.serviceimpl;

import com.example.demo.entity.AuditLog;
import com.example.demo.repository.AuditLogRepository;
import com.example.demo.service.AuditLogService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogServiceImpl(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public AuditLog create(AuditLog entity) {
        return repository.save(entity);
    }

    @Override
    public AuditLog getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AuditLog not found: " + id));
    }

    @Override
    public List<AuditLog> getAll() {
        return repository.findAll();
    }

    @Override
    public AuditLog update(Long id, AuditLog entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("AuditLog not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("AuditLog not found: " + id);
        }
        repository.deleteById(id);
    }
}
