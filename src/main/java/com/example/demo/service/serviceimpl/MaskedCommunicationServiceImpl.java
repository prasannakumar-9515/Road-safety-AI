package com.example.demo.service.serviceimpl;

import com.example.demo.entity.MaskedCommunication;
import com.example.demo.repository.MaskedCommunicationRepository;
import com.example.demo.service.MaskedCommunicationService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MaskedCommunicationServiceImpl implements MaskedCommunicationService {

    private final MaskedCommunicationRepository repository;

    public MaskedCommunicationServiceImpl(MaskedCommunicationRepository repository) {
        this.repository = repository;
    }

    @Override
    public MaskedCommunication create(MaskedCommunication entity) {
        return repository.save(entity);
    }

    @Override
    public MaskedCommunication getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("MaskedCommunication not found: " + id));
    }

    @Override
    public List<MaskedCommunication> getAll() {
        return repository.findAll();
    }

    @Override
    public MaskedCommunication update(Long id, MaskedCommunication entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("MaskedCommunication not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("MaskedCommunication not found: " + id);
        }
        repository.deleteById(id);
    }
}
