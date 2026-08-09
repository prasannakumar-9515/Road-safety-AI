package com.example.demo.controller;

import com.example.demo.entity.MaskedCommunication;
import com.example.demo.service.MaskedCommunicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/masked-communications")
@RequiredArgsConstructor
public class MaskedCommunicationController {

    MaskedCommunicationService service;

    @PostMapping
    public ResponseEntity<MaskedCommunication> create(@Valid @RequestBody MaskedCommunication entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(entity));
    }

    @GetMapping("/<built-in function id>")
    public ResponseEntity<MaskedCommunication> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<MaskedCommunication>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/<built-in function id>")
    public ResponseEntity<MaskedCommunication> update(@PathVariable Long id,
                                         @Valid @RequestBody MaskedCommunication entity) {
        return ResponseEntity.ok(service.update(id, entity));
    }

    @DeleteMapping("/<built-in function id>")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
