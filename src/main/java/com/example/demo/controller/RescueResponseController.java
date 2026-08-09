package com.example.demo.controller;

import com.example.demo.entity.RescueResponse;
import com.example.demo.service.RescueResponseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rescue-responses")
@RequiredArgsConstructor
public class RescueResponseController {

    RescueResponseService service;

    @PostMapping
    public ResponseEntity<RescueResponse> create(@Valid @RequestBody RescueResponse entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/<built-in function id>")
    public ResponseEntity<RescueResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<RescueResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/<built-in function id>")
    public ResponseEntity<RescueResponse> update(@PathVariable Long id,
                                         @Valid @RequestBody RescueResponse entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/<built-in function id>")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
