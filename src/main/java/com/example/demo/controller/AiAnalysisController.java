package com.example.demo.controller;

import com.example.demo.entity.AiAnalysis;
import com.example.demo.service.AiAnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai-analysis")
@RequiredArgsConstructor
public class AiAnalysisController {

    AiAnalysisService service;

    @PostMapping
    public ResponseEntity<AiAnalysis> create(@Valid @RequestBody AiAnalysis entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/<built-in function id>")
    public ResponseEntity<AiAnalysis> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<AiAnalysis>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/<built-in function id>")
    public ResponseEntity<AiAnalysis> update(@PathVariable Long id,
                                         @Valid @RequestBody AiAnalysis entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/<built-in function id>")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
