package com.example.demo.controller;

import com.example.demo.entity.IncidentLocation;
import com.example.demo.service.IncidentLocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incident-locations")
public class IncidentLocationController {

    private final IncidentLocationService service;

    public IncidentLocationController(IncidentLocationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<IncidentLocation> create(@Valid @RequestBody IncidentLocation entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentLocation> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<IncidentLocation>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncidentLocation> update(@PathVariable Long id,
                                         @Valid @RequestBody IncidentLocation entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
