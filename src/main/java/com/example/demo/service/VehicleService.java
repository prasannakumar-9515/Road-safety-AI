package com.example.demo.service;

import com.example.demo.dto.VehicleRequest;
import com.example.demo.dto.VehicleResponse;
import com.example.demo.entity.Vehicle;
import java.util.List;

public interface VehicleService {
    Vehicle create(Vehicle entity);
    Vehicle getById(Long id);
    List<Vehicle> getAll();
    Vehicle update(Long id, Vehicle entity);
    void delete(Long id);

    VehicleResponse registerVehicle(String ownerEmail, VehicleRequest request);
    List<VehicleResponse> getMyVehicles(String ownerEmail);
    VehicleResponse getVehicleById(String ownerEmail, Long id);
    VehicleResponse updateVehicle(String ownerEmail, Long id, VehicleRequest request);
    void deleteVehicle(String ownerEmail, Long id);
}

