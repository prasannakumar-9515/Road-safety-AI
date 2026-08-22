package com.example.demo.controller;

import com.example.demo.entity.RescueResponse;
import com.example.demo.service.RescueResponseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rescue-responses")
public class RescueResponseController {

    private final RescueResponseService service;

    public RescueResponseController(RescueResponseService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RescueResponse> create(@Valid @RequestBody RescueResponse entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RescueResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<RescueResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<RescueResponse> update(@PathVariable Long id,
                                         @Valid @RequestBody RescueResponse entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
