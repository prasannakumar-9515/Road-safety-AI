package com.example.demo.service.serviceimpl;

import com.example.demo.entity.EmergencyContact;
import com.example.demo.entity.User;
import com.example.demo.repository.EmergencyContactRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EmergencyContactService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmergencyContactServiceImpl implements EmergencyContactService {

    private final EmergencyContactRepository repository;
    private final UserRepository userRepository;

    public EmergencyContactServiceImpl(EmergencyContactRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public EmergencyContact create(String userEmail, EmergencyContact entity) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        entity.setUser(user);
        return repository.save(entity);
    }

    @Override
    public EmergencyContact getById(String userEmail, Long id) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        EmergencyContact contact = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("EmergencyContact not found: " + id));

        if (!contact.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("EmergencyContact not found: " + id);
        }
        return contact;
    }

    @Override
    public List<EmergencyContact> getAll(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return repository.findByUser(user);
    }

    @Override
    @Transactional
    public EmergencyContact update(String userEmail, Long id, EmergencyContact entity) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        EmergencyContact existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("EmergencyContact not found: " + id));

        if (!existing.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("EmergencyContact not found: " + id);
        }

        existing.setName(entity.getName());
        existing.setRelationship(entity.getRelationship());
        existing.setPhone(entity.getPhone());
        existing.setPriority(entity.getPriority());
        existing.setActive(entity.getActive());

        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(String userEmail, Long id) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        EmergencyContact existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("EmergencyContact not found: " + id));

        if (!existing.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("EmergencyContact not found: " + id);
        }
        repository.delete(existing);
    }
}
