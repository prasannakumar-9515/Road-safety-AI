package com.example.demo.controller;

import com.example.demo.entity.IncidentEvidence;
import com.example.demo.service.IncidentEvidenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incident-evidence")
@RequiredArgsConstructor
public class IncidentEvidenceController {

  IncidentEvidenceService service;

    @PostMapping
    public ResponseEntity<IncidentEvidence> create(@Valid @RequestBody IncidentEvidence entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/<built-in function id>")
    public ResponseEntity<IncidentEvidence> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<IncidentEvidence>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/<built-in function id>")
    public ResponseEntity<IncidentEvidence> update(@PathVariable Long id,
                                         @Valid @RequestBody IncidentEvidence entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/<built-in function id>")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
