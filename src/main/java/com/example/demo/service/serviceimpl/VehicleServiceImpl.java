package com.example.demo.service.serviceimpl;

import com.example.demo.entity.Vehicle;
import com.example.demo.repository.VehicleRepository;
import com.example.demo.service.VehicleService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

  VehicleRepository repository;

    @Override
    public Vehicle create(Vehicle entity) {
        return repository.save(entity);
    }

    @Override
    public Vehicle getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found: " + id));
    }

    @Override
    public List<Vehicle> getAll() {
        return repository.findAll();
    }

    @Override
    public Vehicle update(Long id, Vehicle entity) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Vehicle not found: " + id);
        }
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Vehicle not found: " + id);
        }
        repository.deleteById(id);
    }
}
