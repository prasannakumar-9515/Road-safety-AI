package com.example.demo.service.serviceimpl;

import com.example.demo.entity.AiAnalysis;
import com.example.demo.repository.AiAnalysisRepository;
import com.example.demo.service.AiAnalysisService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AiAnalysisServiceImpl implements AiAnalysisService {

    private final AiAnalysisRepository repository;

    public AiAnalysisServiceImpl(AiAnalysisRepository repository) {
        this.repository = repository;
    }

    @Override
    public AiAnalysis create(AiAnalysis entity) {
        return repository.save(entity);
    }

    @Override
    public AiAnalysis getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AiAnalysis not found: " + id));
    }

    @Override
    public List<AiAnalysis> getAll() {
        return repository.findAll();
    }

    @Override
    public AiAnalysis update(Long id, AiAnalysis entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("AiAnalysis not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("AiAnalysis not found: " + id);
        }
        repository.deleteById(id);
    }
}
