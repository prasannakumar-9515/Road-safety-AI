package com.example.demo.service.serviceimpl;

import com.example.demo.entity.Authority;
import com.example.demo.repository.AuthorityRepository;
import com.example.demo.service.AuthorityService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuthorityServiceImpl implements AuthorityService {

    private final AuthorityRepository repository;

    public AuthorityServiceImpl(AuthorityRepository repository) {
        this.repository = repository;
    }

    @Override
    public Authority create(Authority entity) {
        return repository.save(entity);
    }

    @Override
    public Authority getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Authority not found: " + id));
    }

    @Override
    public List<Authority> getAll() {
        return repository.findAll();
    }

    @Override
    public Authority update(Long id, Authority entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Authority not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Authority not found: " + id);
        }
        repository.deleteById(id);
    }
}
