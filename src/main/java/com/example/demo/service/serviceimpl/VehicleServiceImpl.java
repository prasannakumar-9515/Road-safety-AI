package com.example.demo.service.serviceimpl;

import com.example.demo.dto.VehicleRequest;
import com.example.demo.dto.VehicleResponse;
import com.example.demo.entity.User;
import com.example.demo.entity.Vehicle;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.VehicleRepository;
import com.example.demo.service.VehicleService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository repository;
    private final UserRepository userRepository;

    public VehicleServiceImpl(VehicleRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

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

    @Override
    public VehicleResponse registerVehicle(String ownerEmail, VehicleRequest request) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new EntityNotFoundException("Owner not found for email: " + ownerEmail));

        if (repository.existsByVehicleNumber(request.getVehicleNumber())) {
            throw new IllegalArgumentException("Vehicle number is already registered: " + request.getVehicleNumber());
        }

        Vehicle vehicle = Vehicle.builder()
                .owner(owner)
                .vehicleNumber(request.getVehicleNumber())
                .vehicleType(request.getVehicleType())
                .vehicleModel(request.getVehicleModel())
                .vehicleMake(request.getVehicleMake())
                .registrationDate(request.getRegistrationDate())
                .build();

        Vehicle saved = repository.save(vehicle);
        return mapToResponse(saved);
    }

    @Override
    public List<VehicleResponse> getMyVehicles(String ownerEmail) {
        List<Vehicle> vehicles = repository.findByOwnerEmail(ownerEmail);
        return vehicles.stream().map(this::mapToResponse).toList();
    }

    @Override
    public VehicleResponse getVehicleById(String ownerEmail, Long id) {
        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found with ID: " + id));

        if (!vehicle.getOwner().getEmail().equals(ownerEmail)) {
            throw new EntityNotFoundException("Vehicle not found with ID: " + id);
        }

        return mapToResponse(vehicle);
    }

    @Override
    public VehicleResponse updateVehicle(String ownerEmail, Long id, VehicleRequest request) {
        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found with ID: " + id));

        if (!vehicle.getOwner().getEmail().equals(ownerEmail)) {
            throw new EntityNotFoundException("Vehicle not found with ID: " + id);
        }

        if (request.getVehicleNumber() != null && !request.getVehicleNumber().equals(vehicle.getVehicleNumber())) {
            if (repository.existsByVehicleNumber(request.getVehicleNumber())) {
                throw new IllegalArgumentException("Vehicle number is already registered: " + request.getVehicleNumber());
            }
            vehicle.setVehicleNumber(request.getVehicleNumber());
        }

        if (request.getVehicleType() != null) {
            vehicle.setVehicleType(request.getVehicleType());
        }
        if (request.getVehicleModel() != null) {
            vehicle.setVehicleModel(request.getVehicleModel());
        }
        if (request.getVehicleMake() != null) {
            vehicle.setVehicleMake(request.getVehicleMake());
        }
        if (request.getRegistrationDate() != null) {
            vehicle.setRegistrationDate(request.getRegistrationDate());
        }

        Vehicle updated = repository.save(vehicle);
        return mapToResponse(updated);
    }

    @Override
    public void deleteVehicle(String ownerEmail, Long id) {

        Vehicle vehicle = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found with ID: " + id));

        if (!vehicle.getOwner().getEmail().equals(ownerEmail)) {
            throw new EntityNotFoundException("Vehicle not found with ID: " + id);
        }

        repository.delete(vehicle);
    }

    private VehicleResponse mapToResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .ownerId(vehicle.getOwner() != null ? vehicle.getOwner().getId() : null)
                .ownerName(vehicle.getOwner() != null ? vehicle.getOwner().getFullName() : null)
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleType(vehicle.getVehicleType())
                .vehicleModel(vehicle.getVehicleModel())
                .vehicleMake(vehicle.getVehicleMake())
                .registrationDate(vehicle.getRegistrationDate())
                .createdAt(vehicle.getCreatedAt())
                .build();
    }
}
