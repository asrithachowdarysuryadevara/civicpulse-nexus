
package com.civicpulse.grievance.service;

import com.civicpulse.grievance.client.CitizenClient;
import com.civicpulse.grievance.client.CitizenInfo;
import com.civicpulse.grievance.dto.*;
import com.civicpulse.grievance.entity.*;
import com.civicpulse.grievance.exception.BusinessRuleException;
import com.civicpulse.grievance.exception.ResourceNotFoundException;
import com.civicpulse.grievance.repository.GrievanceHistoryRepository;
import com.civicpulse.grievance.repository.GrievanceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.UUID;

@Service
public class GrievanceService {

    private static final List<GrievanceStatus> OPEN = List.of(
            GrievanceStatus.REGISTERED,
            GrievanceStatus.ASSIGNED,
            GrievanceStatus.IN_PROGRESS
    );

    private static final List<GrievanceStatus> DONE = List.of(
            GrievanceStatus.RESOLVED,
            GrievanceStatus.CLOSED
    );

    private final GrievanceRepository repo;
    private final GrievanceHistoryRepository historyRepo;
    private final CitizenClient citizenClient;
    private final int extensionHours;
    private final int maxLevel;

    public GrievanceService(
            GrievanceRepository repo,
            GrievanceHistoryRepository historyRepo,
            CitizenClient citizenClient,
            @Value("${civic.escalation.extension-hours:24}") int extensionHours,
            @Value("${civic.escalation.max-level:3}") int maxLevel) {

        this.repo = repo;
        this.historyRepo = historyRepo;
        this.citizenClient = citizenClient;
        this.extensionHours = extensionHours;
        this.maxLevel = maxLevel;
    }

    @Transactional
    public GrievanceResponse register(GrievanceRequest req) {

        CitizenInfo citizen = citizenClient.getCitizen(req.citizenId());

        Grievance g = new Grievance();

        g.setCitizenId(citizen.id());
        g.setCitizenCode(citizen.citizenCode());
        g.setCitizenName(citizen.fullName());
        g.setWardNumber(citizen.wardNumber());
        g.setCategory(req.category());
        g.setSeverity(req.severity());
        g.setTitle(req.title().trim());
        g.setDescription(req.description().trim());
        g.setLocation(req.location());

        g.setDepartment(req.category().getDepartment());
        g.setStatus(GrievanceStatus.REGISTERED);
        g.setEscalationLevel(0);

        int hours = SlaPolicy.slaHours(req.category(), req.severity());
        LocalDateTime now = LocalDateTime.now();

        g.setSlaHours(hours);
        g.setSlaDueAt(SlaPolicy.dueAt(now, hours));
        g.setSlaBreached(false);

        String grievanceNumber = "GRV-" + Year.now().getValue()
                + "-" + UUID.randomUUID()
                .toString().substring(0, 6).toUpperCase();

        g.setGrievanceNumber(grievanceNumber);

        repo.save(g);

        addHistory(g, "REGISTERED", null,
                GrievanceStatus.REGISTERED,
                "Grievance registered successfully", "citizen");

        return GrievanceResponse.from(g);
    }

    @Transactional(readOnly = true)
    public GrievanceResponse getById(Long id) {
        return GrievanceResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public GrievanceResponse getByNumber(String number) {

        Grievance g = repo.findByGrievanceNumber(number)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Grievance not found: " + number));

        return GrievanceResponse.from(g);
    }

    @Transactional(readOnly = true)
    public List<GrievanceResponse> list(
            GrievanceStatus status,
            Department department,
            Integer ward,
            Long citizenId) {

        return repo.findAll(
                Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .filter(g -> status == null || g.getStatus() == status)
                .filter(g -> department == null ||
                        g.getDepartment() == department)
                .filter(g -> ward == null ||
                        ward.equals(g.getWardNumber()))
                .filter(g -> citizenId == null ||
                        citizenId.equals(g.getCitizenId()))
                .map(GrievanceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> history(Long id) {

        find(id);

        return historyRepo
                .findByGrievanceIdOrderByCreatedAtAsc(id)
                .stream()
                .map(HistoryResponse::from)
                .toList();
    }

    @Transactional
    public GrievanceResponse assign(Long id, AssignRequest req) {

        Grievance g = find(id);

        if (g.getStatus() != GrievanceStatus.REGISTERED &&
                g.getStatus() != GrievanceStatus.ASSIGNED) {

            throw new BusinessRuleException(
                    "Only REGISTERED or ASSIGNED grievances can be reassigned.");
        }

        GrievanceStatus from = g.getStatus();

        if (req.department() != null) {
            g.setDepartment(req.department());
        }

        g.setAssignedOfficer(req.officerName().trim());
        g.setStatus(GrievanceStatus.ASSIGNED);

        addHistory(g, "ASSIGNED", from,
                GrievanceStatus.ASSIGNED,
                "Assigned to " + g.getAssignedOfficer()
                        + (req.remarks() == null ? "" : " - " + req.remarks()),
                "admin");

        return GrievanceResponse.from(g);
    }

    @Transactional
    public GrievanceResponse updateStatus(
            Long id, StatusUpdateRequest req) {

        Grievance g = find(id);

        GrievanceStatus from = g.getStatus();
        GrievanceStatus to = req.status();

        if (to == GrievanceStatus.ASSIGNED) {
            throw new BusinessRuleException(
                    "Use the assign endpoint to assign a grievance.");
        }

        if (!from.canMoveTo(to)) {
            throw new BusinessRuleException(
                    "Invalid status transition: " + from + " to " + to);
        }

        if (to == GrievanceStatus.RESOLVED) {

            if (req.resolutionNotes() == null ||
                    req.resolutionNotes().trim().length() < 10) {
                throw new BusinessRuleException(
                        "Resolution notes must contain at least 10 characters.");
            }

            g.setResolutionNotes(req.resolutionNotes().trim());
            g.setResolvedAt(LocalDateTime.now());
        }

        if (to == GrievanceStatus.REJECTED &&
                (req.remarks() == null || req.remarks().isBlank())) {
            throw new BusinessRuleException(
                    "Remarks are required when rejecting a grievance.");
        }

        if (to == GrievanceStatus.CLOSED) {
            g.setClosedAt(LocalDateTime.now());
        }

        if (from == GrievanceStatus.RESOLVED &&
                to == GrievanceStatus.IN_PROGRESS) {
            g.setResolvedAt(null);
        }

        g.setStatus(to);

        addHistory(g, "STATUS_UPDATED", from, to,
                req.remarks(),
                req.performedBy() == null ? "admin" : req.performedBy());

        return GrievanceResponse.from(g);
    }

    @Transactional
    public GrievanceResponse escalate(Long id) {

        Grievance g = find(id);

        if (!OPEN.contains(g.getStatus())) {
            throw new BusinessRuleException(
                    "Only open grievances can be escalated.");
        }

        if (g.getEscalationLevel() >= maxLevel) {
            throw new BusinessRuleException(
                    "Maximum escalation level reached.");
        }

        int level = g.getEscalationLevel() + 1;

        g.setEscalationLevel(level);
        g.setSlaBreached(true);
        g.setSlaDueAt(g.getSlaDueAt().plusHours(extensionHours));

        addHistory(g, "ESCALATED", g.getStatus(), g.getStatus(),
                "Escalated to level " + level, "system");

        return GrievanceResponse.from(g);
    }

    @Transactional
    public int escalateOverdue() {

        List<Grievance> overdue =
                repo.findByStatusInAndSlaDueAtBefore(
                        OPEN, LocalDateTime.now());

        int count = 0;

        for (Grievance g : overdue) {

            if (g.getEscalationLevel() < maxLevel) {

                int level = g.getEscalationLevel() + 1;

                g.setEscalationLevel(level);
                g.setSlaBreached(true);
                g.setSlaDueAt(
                        g.getSlaDueAt().plusHours(extensionHours));

                addHistory(g, "AUTO_ESCALATED",
                        g.getStatus(), g.getStatus(),
                        "Automatically escalated to level " + level,
                        "system");

                count++;
            }
        }

        return count;
    }

    @Transactional
    public GrievanceResponse simulateBreach(Long id) {

        Grievance g = find(id);

        if (!OPEN.contains(g.getStatus())) {
            throw new BusinessRuleException(
                    "Only open grievances can have an SLA breach.");
        }

        g.setSlaDueAt(LocalDateTime.now().minusMinutes(1));
        g.setSlaBreached(true);

        addHistory(g, "SLA_BREACH", g.getStatus(), g.getStatus(),
                "SLA breach simulated for testing", "admin");

        return GrievanceResponse.from(g);
    }

    @Transactional(readOnly = true)
    public DashboardSummary dashboard() {

        LocalDateTime monthStart = LocalDateTime.now()
                .withDayOfMonth(1)
                .toLocalDate()
                .atStartOfDay();

        long total = repo.count();
        long rejected = repo.countByStatus(GrievanceStatus.REJECTED);
        long resolved = repo.countByStatus(GrievanceStatus.RESOLVED);
        long closed = repo.countByStatus(GrievanceStatus.CLOSED);

        long completed = resolved + closed;
        long open = repo.countByStatusIn(OPEN);

        double resolutionRate = total - rejected == 0
                ? 0
                : Math.round(completed * 100.0 / (total - rejected));

        long completedWithinSla =
                repo.countByStatusInAndSlaBreachedFalse(DONE);

        double slaCompliance = completed == 0
                ? 100
                : Math.round(completedWithinSla * 100.0 / completed);

        Map<String, Long> byStatus = new LinkedHashMap<>();

        for (GrievanceStatus status : GrievanceStatus.values()) {
            byStatus.put(status.name(), repo.countByStatus(status));
        }

        return new DashboardSummary(
                citizenClient.countCitizens(),
                repo.countByCreatedAtAfter(monthStart),
                total,
                open,
                completed,
                resolutionRate,
                repo.countByStatusInAndSlaBreachedTrue(OPEN),
                slaCompliance,
                byStatus
        );
    }

    private Grievance find(Long id) {

        return repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Grievance not found with id " + id));
    }

    private void addHistory(
            Grievance g,
            String action,
            GrievanceStatus from,
            GrievanceStatus to,
            String remarks,
            String by) {

        historyRepo.save(new GrievanceHistory(
                g.getId(), action, from, to, remarks, by));
    }
}
