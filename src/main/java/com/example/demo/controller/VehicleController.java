package com.example.demo.controller;

import com.example.demo.dto.VehicleRequest;
import com.example.demo.dto.VehicleResponse;
import com.example.demo.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService service;

    public VehicleController(VehicleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> registerVehicle(Authentication authentication,
                                                            @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.registerVehicle(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getMyVehicles(Authentication authentication) {
        return ResponseEntity.ok(service.getMyVehicles(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(Authentication authentication,
                                                           @PathVariable Long id) {
        return ResponseEntity.ok(service.getVehicleById(authentication.getName(), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(Authentication authentication,
                                                          @PathVariable Long id,
                                                          @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(service.updateVehicle(authentication.getName(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(Authentication authentication,
                                              @PathVariable Long id) {

        service.deleteVehicle(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
