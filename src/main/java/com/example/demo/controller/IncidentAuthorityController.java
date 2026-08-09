package com.example.demo.controller;

import com.example.demo.entity.IncidentAuthority;
import com.example.demo.service.IncidentAuthorityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incident-authorities")
@RequiredArgsConstructor
public class IncidentAuthorityController {

    IncidentAuthorityService service;

    @PostMapping
    public ResponseEntity<IncidentAuthority> create(@Valid @RequestBody IncidentAuthority entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/<built-in function id>")
    public ResponseEntity<IncidentAuthority> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<IncidentAuthority>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/<built-in function id>")
    public ResponseEntity<IncidentAuthority> update(@PathVariable Long id,
                                         @Valid @RequestBody IncidentAuthority entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/<built-in function id>")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
