package com.example.demo.controller;

import com.example.demo.entity.IncidentType;
import com.example.demo.service.IncidentTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incident-types")
public class IncidentTypeController {

    private final IncidentTypeService service;

    public IncidentTypeController(IncidentTypeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<IncidentType> create(@Valid @RequestBody IncidentType entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentType> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<IncidentType>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncidentType> update(@PathVariable Long id,
                                         @Valid @RequestBody IncidentType entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
