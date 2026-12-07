
package com.civicpulse.service_management_service.service;

import com.civicpulse.service_management_service.entity.ServiceApplication;
import com.civicpulse.service_management_service.repository.ApplicationRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    public ServiceApplication createApplication(ServiceApplication application) {
        application.setStatus("SUBMITTED");
        application.setDocumentStatus("PENDING");
        application.setSubmittedAt(LocalDateTime.now());
        return applicationRepository.save(application);
    }

    public List<ServiceApplication> getAllApplications() {
        return applicationRepository.findAll();
    }

    public ServiceApplication getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    public ServiceApplication updateStatus(Long id, String status) {

        ServiceApplication application = getApplicationById(id);
        String currentStatus = application.getStatus();

        if ((currentStatus.equals("SUBMITTED") && status.equals("VERIFIED"))
                || (currentStatus.equals("VERIFIED") && status.equals("APPROVED"))
                || (currentStatus.equals("APPROVED") && status.equals("ISSUED"))) {

            application.setStatus(status);

            if (status.equals("APPROVED")) {
                application.setApprovedAt(LocalDateTime.now());
            }

            return applicationRepository.save(application);
        }

        throw new IllegalArgumentException("Invalid status transition");
    }

    public ServiceApplication verifyDocument(Long id, String documentStatus) {

        ServiceApplication application = getApplicationById(id);

        if (!documentStatus.equals("VERIFIED")
                && !documentStatus.equals("REJECTED")) {
            throw new IllegalArgumentException("Invalid document status");
        }

        application.setDocumentStatus(documentStatus);
        return applicationRepository.save(application);
    }

    public String getSlaStatus(Long id) {

        ServiceApplication application = getApplicationById(id);

        if (application.getSubmittedAt() == null) {
            return "SLA information unavailable";
        }

        if (application.getApprovedAt() != null) {
            long hours = ChronoUnit.HOURS.between(
                    application.getSubmittedAt(),
                    application.getApprovedAt());

            return hours <= 48 ? "COMPLETED WITHIN SLA"
                    : "SLA BREACHED";
        }

        if (LocalDateTime.now().isAfter(
                application.getSubmittedAt().plusHours(48))) {
            return "SLA BREACHED";
        }

        return "WITHIN SLA";
    }
}
