package com.example.demo.controller;

import com.example.demo.entity.NearbyService;
import com.example.demo.service.NearbyServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nearby-services")
@RequiredArgsConstructor
public class NearbyServiceController {

  NearbyServiceService service;

    @PostMapping
    public ResponseEntity<NearbyService> create(@Valid @RequestBody NearbyService entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/<built-in function id>")
    public ResponseEntity<NearbyService> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<NearbyService>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/<built-in function id>")
    public ResponseEntity<NearbyService> update(@PathVariable Long id,
                                         @Valid @RequestBody NearbyService entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/<built-in function id>")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
