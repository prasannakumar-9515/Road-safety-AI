package com.example.demo.service.serviceimpl;

import com.example.demo.dto.EmergencyRequest;
import com.example.demo.dto.EmergencyResponse;
import com.example.demo.entity.Emergency;
import com.example.demo.entity.User;
import com.example.demo.entity.Vehicle;
import com.example.demo.repository.EmergencyRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.VehicleRepository;
import com.example.demo.service.EmergencyService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmergencyServiceImpl implements EmergencyService {

    private final EmergencyRepository emergencyRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    public EmergencyServiceImpl(
            EmergencyRepository emergencyRepository,
            UserRepository userRepository,
            VehicleRepository vehicleRepository) {

        this.emergencyRepository = emergencyRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public EmergencyResponse createEmergency(
            String userEmail,
            EmergencyRequest request) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "User not found"));

        Vehicle vehicle = vehicleRepository
                .findById(request.getVehicleId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Vehicle not found with ID: "
                                        + request.getVehicleId()));

        // Make sure the vehicle belongs to the logged-in user
        if (!vehicle.getOwner().getEmail().equals(userEmail)) {
            throw new EntityNotFoundException(
                    "Vehicle not found with ID: "
                            + request.getVehicleId());
        }

        Emergency emergency = Emergency.builder()
                .user(user)
                .vehicle(vehicle)
                .emergencyType(request.getEmergencyType())
                .description(request.getDescription())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .status("CREATED")
                .build();

        Emergency saved = emergencyRepository.save(emergency);

        return mapToResponse(saved);
    }

    @Override
    public List<EmergencyResponse> getMyEmergencies(
            String userEmail) {

        return emergencyRepository
                .findByUserEmail(userEmail)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public EmergencyResponse getEmergencyById(
            String userEmail,
            Long id) {

        Emergency emergency = emergencyRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Emergency not found with ID: " + id));

        if (!emergency.getUser().getEmail().equals(userEmail)) {
            throw new EntityNotFoundException(
                    "Emergency not found with ID: " + id);
        }

        return mapToResponse(emergency);
    }

    @Override
    public EmergencyResponse updateStatus(
            String userEmail,
            Long id,
            String status) {

        Emergency emergency = emergencyRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Emergency not found with ID: " + id));

        if (!emergency.getUser().getEmail().equals(userEmail)) {
            throw new EntityNotFoundException(
                    "Emergency not found with ID: " + id);
        }

        emergency.setStatus(status);

        Emergency updated = emergencyRepository.save(emergency);

        return mapToResponse(updated);
    }

    @Override
    public void deleteEmergency(
            String userEmail,
            Long id) {

        Emergency emergency = emergencyRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Emergency not found with ID: " + id));

        if (!emergency.getUser().getEmail().equals(userEmail)) {
            throw new EntityNotFoundException(
                    "Emergency not found with ID: " + id);
        }

        emergencyRepository.delete(emergency);
    }

    private EmergencyResponse mapToResponse(
            Emergency emergency) {

        return EmergencyResponse.builder()
                .id(emergency.getId())
                .userId(emergency.getUser().getId())
                .vehicleId(emergency.getVehicle().getId())
                .vehicleNumber(
                        emergency.getVehicle().getVehicleNumber())
                .emergencyType(emergency.getEmergencyType())
                .description(emergency.getDescription())
                .latitude(emergency.getLatitude())
                .longitude(emergency.getLongitude())
                .status(emergency.getStatus())
                .createdAt(emergency.getCreatedAt())
                .updatedAt(emergency.getUpdatedAt())
                .build();
    }
}