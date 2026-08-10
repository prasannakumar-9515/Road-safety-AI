package com.example.demo.controller;

import com.example.demo.entity.IncidentAuthority;
import com.example.demo.service.IncidentAuthorityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incident-authorities")
public class IncidentAuthorityController {

    private final IncidentAuthorityService service;

    public IncidentAuthorityController(IncidentAuthorityService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<IncidentAuthority> create(@Valid @RequestBody IncidentAuthority entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentAuthority> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<IncidentAuthority>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncidentAuthority> update(@PathVariable Long id,
                                         @Valid @RequestBody IncidentAuthority entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
