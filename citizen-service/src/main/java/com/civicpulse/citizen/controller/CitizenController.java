
package com.civicpulse.citizen.controller;

import com.civicpulse.citizen.dto.CitizenRequest;
import com.civicpulse.citizen.dto.CitizenResponse;
import com.civicpulse.citizen.service.CitizenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citizens")
public class CitizenController {

    private final CitizenService service;

    public CitizenController(CitizenService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CitizenResponse> register(
            @Valid @RequestBody CitizenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.register(request));
    }

    @GetMapping
    public ResponseEntity<List<CitizenResponse>> getAll(
            @RequestParam(required = false) Integer ward,
            @RequestParam(required = false) String name) {

        if (ward != null) {
            return ResponseEntity.ok(service.getByWard(ward));
        }

        if (name != null && !name.isBlank()) {
            return ResponseEntity.ok(service.searchByName(name));
        }

        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitizenResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<CitizenResponse> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(service.getByCode(code));
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count() {
        return ResponseEntity.ok(service.count());
    }
}
