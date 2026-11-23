
package com.civicpulse.citizen.service;

import com.civicpulse.citizen.dto.CitizenRequest;
import com.civicpulse.citizen.dto.CitizenResponse;
import com.civicpulse.citizen.entity.Citizen;
import com.civicpulse.citizen.exception.DuplicateResourceException;
import com.civicpulse.citizen.exception.ResourceNotFoundException;
import com.civicpulse.citizen.repository.CitizenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
public class CitizenService {

    private final CitizenRepository repository;

    public CitizenService(CitizenRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CitizenResponse register(CitizenRequest request) {

        if (repository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered");
        }

        if (repository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException("Phone already registered");
        }

        if (repository.existsByAadhaarNumber(request.aadhaarNumber())) {
            throw new DuplicateResourceException("Aadhaar already registered");
        }

        Citizen citizen = new Citizen();
        citizen.setCitizenCode("TMP-" + UUID.randomUUID().toString().substring(0, 8));
        citizen.setFullName(request.fullName().trim());
        citizen.setEmail(request.email().trim().toLowerCase());
        citizen.setPhone(request.phone());
        citizen.setAadhaarNumber(request.aadhaarNumber());
        citizen.setGender(request.gender());
        citizen.setDateOfBirth(request.dateOfBirth());
        citizen.setWardNumber(request.wardNumber());
        citizen.setAddress(request.address().trim());

        Citizen saved = repository.save(citizen);

        saved.setCitizenCode(String.format(
                "CTZ-%d-%06d", Year.now().getValue(), saved.getId()));

        return CitizenResponse.from(saved);
    }

    public CitizenResponse getById(Long id) {
        Citizen citizen = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Citizen not found with id: " + id));
        return CitizenResponse.from(citizen);
    }

    public CitizenResponse getByCode(String code) {
        Citizen citizen = repository.findByCitizenCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Citizen not found with code: " + code));
        return CitizenResponse.from(citizen);
    }

    public List<CitizenResponse> getAll() {
        return repository.findAll().stream()
                .map(CitizenResponse::from)
                .toList();
    }

    public List<CitizenResponse> getByWard(Integer wardNumber) {
        return repository.findByWardNumber(wardNumber).stream()
                .map(CitizenResponse::from)
                .toList();
    }

    public List<CitizenResponse> searchByName(String name) {
        return repository.findByFullNameContainingIgnoreCase(name).stream()
                .map(CitizenResponse::from)
                .toList();
    }

    public long count() {
        return repository.count();
    }
}
