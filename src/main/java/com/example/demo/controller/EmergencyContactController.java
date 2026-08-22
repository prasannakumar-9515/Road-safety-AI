package com.example.demo.controller;

import com.example.demo.entity.EmergencyContact;
import com.example.demo.service.EmergencyContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emergency-contacts")
public class EmergencyContactController {

    private final EmergencyContactService service;

    public EmergencyContactController(EmergencyContactService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EmergencyContact> create(
            Authentication authentication,
            @Valid @RequestBody EmergencyContact entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(authentication.getName(), entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmergencyContact> getById(
            Authentication authentication,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(authentication.getName(), id));
    }

    @GetMapping
    public ResponseEntity<List<EmergencyContact>> getAll(
            Authentication authentication) {
        return ResponseEntity.ok(service.getAll(authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmergencyContact> update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody EmergencyContact entity) {
        return ResponseEntity.ok(service.update(authentication.getName(), id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            Authentication authentication,
            @PathVariable Long id) {
        service.delete(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
