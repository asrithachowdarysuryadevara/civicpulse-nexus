
package com.civicpulse.service_management_service.controller;

import com.civicpulse.service_management_service.entity.ServiceApplication;
import com.civicpulse.service_management_service.service.ApplicationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "http://localhost:5173")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ServiceApplication> createApplication(
            @RequestBody ServiceApplication application) {
        return ResponseEntity.ok(applicationService.createApplication(application));
    }

    @GetMapping
    public ResponseEntity<List<ServiceApplication>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getApplicationById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(applicationService.getApplicationById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping(value = "/{id}/status", consumes = "application/json")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody StatusRequest request) {
        try {
            return ResponseEntity.ok(
                    applicationService.updateStatus(id, request.getStatus()));
        } catch (RuntimeException e) {
            if ("Application not found".equals(e.getMessage())) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping(value = "/{id}/document", consumes = "application/json")
    public ResponseEntity<?> verifyDocument(
            @PathVariable Long id,
            @RequestBody StatusRequest request) {
        try {
            return ResponseEntity.ok(
                    applicationService.verifyDocument(id, request.getStatus()));
        } catch (RuntimeException e) {
            if ("Application not found".equals(e.getMessage())) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/sla")
    public ResponseEntity<?> getSlaStatus(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    applicationService.getSlaStatus(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    public static class StatusRequest {
        private String status;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
