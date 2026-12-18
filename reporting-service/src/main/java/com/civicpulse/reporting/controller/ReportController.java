
package com.civicpulse.reporting.controller;

import com.civicpulse.reporting.domain.*;
import com.civicpulse.reporting.repository.*;
import com.civicpulse.reporting.service.MetricsService;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final MetricEventRepository events;
    private final FeedbackRepository feedback;
    private final MetricsService metrics;

    public ReportController(
            MetricEventRepository e,
            FeedbackRepository f,
            MetricsService m) {
        events = e;
        feedback = f;
        metrics = m;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {

        var all = events.findAll();

        long filed = count(all, "GRIEVANCE_FILED");
        long resolved = count(all, "GRIEVANCE_RESOLVED");
        long escalated = count(all, "GRIEVANCE_ESCALATED");

        long within = all.stream()
                .filter(e -> "GRIEVANCE_RESOLVED".equals(e.getEventType())
                        && Boolean.TRUE.equals(e.getWithinSla()))
                .count();

        BigDecimal revenue = sum(all, "CERTIFICATE_ISSUED");
        BigDecimal welfare = sum(all, "WELFARE_DISBURSED");

        double satisfaction = feedback.findAll().stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0);

        double mttr = all.stream()
                .filter(e -> "GRIEVANCE_RESOLVED".equals(e.getEventType())
                        && e.getResolutionHours() != null)
                .mapToInt(MetricEvent::getResolutionHours)
                .average()
                .orElse(0);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("citizenSatisfaction", round(satisfaction));
        result.put("serviceSla", resolved == 0 ? 0 : round(within * 100.0 / resolved));
        result.put("revenueCollected", revenue);
        result.put("welfareDisbursed", welfare);
        result.put("grievancesFiled", filed);
        result.put("grievancesResolved", resolved);
        result.put("grievancesEscalated", escalated);
        result.put("resolutionRate", filed == 0 ? 0 : round(resolved * 100.0 / filed));
        result.put("mttrHours", round(mttr));
        result.put("applicationsSubmitted", count(all, "APPLICATION_SUBMITTED"));
        result.put("certificatesIssued", count(all, "CERTIFICATE_ISSUED"));

        return result;
    }

    @GetMapping("/departments")
    public List<Map<String, Object>> departments() {

        Map<String, List<MetricEvent>> by = new TreeMap<>();

        for (var e : events.findAll()) {
            if (e.getDepartment() != null) {
                by.computeIfAbsent(e.getDepartment(), k -> new ArrayList<>()).add(e);
            }
        }

        return by.entrySet().stream().map(x -> {
            long r = x.getValue().stream()
                    .filter(e -> e.getEventType().equals("GRIEVANCE_RESOLVED"))
                    .count();

            long ok = x.getValue().stream()
                    .filter(e -> e.getEventType().equals("GRIEVANCE_RESOLVED")
                            && Boolean.TRUE.equals(e.getWithinSla()))
                    .count();

            return Map.<String, Object>of(
                    "department", x.getKey(),
                    "filed", x.getValue().stream()
                            .filter(e -> e.getEventType().equals("GRIEVANCE_FILED"))
                            .count(),
                    "resolved", r,
                    "slaPercent", r == 0 ? 0 : round(ok * 100.0 / r)
            );
        }).toList();
    }

    @GetMapping("/trend")
    public List<Map<String, Object>> trend(
            @RequestParam(defaultValue = "7") int days) {

        if (days < 1 || days > 365) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "days must be between 1 and 365");
        }

        List<Map<String, Object>> out = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate d = today.minusDays(i);

            long f = events.findAll().stream()
                    .filter(e -> "GRIEVANCE_FILED".equals(e.getEventType())
                            && e.getOccurredAt() != null
                            && e.getOccurredAt().toLocalDate().equals(d))
                    .count();

            long r = events.findAll().stream()
                    .filter(e -> "GRIEVANCE_RESOLVED".equals(e.getEventType())
                            && e.getOccurredAt() != null
                            && e.getOccurredAt().toLocalDate().equals(d))
                    .count();

            out.add(Map.of(
                    "date", d.toString(),
                    "filed", f,
                    "resolved", r
            ));
        }

        return out;
    }

    @PostMapping("/feedback")
    public ResponseEntity<Feedback> addFeedback(
            @RequestBody Map<String, Object> body) {

        int rating;

        try {
            rating = Integer.parseInt(body.get("rating").toString());
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "rating is required");
        }

        if (rating < 1 || rating > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "rating must be between 1 and 5");
        }

        Feedback f = new Feedback();
        f.setRating(rating);
        f.setComment(Objects.toString(body.get("comment"), ""));

        return ResponseEntity.status(201).body(feedback.save(f));
    }

    @PostMapping("/events/{eventType}")
    public ResponseEntity<MetricEvent> addEvent(
            @PathVariable String eventType,
            @RequestBody Map<String, Object> body) {

        return ResponseEntity.status(201)
                .body(metrics.record(eventType, body));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export() {

        StringBuilder s = new StringBuilder(
                "Department,Filed,Resolved,SLA Percent\n");

        for (var d : departments()) {
            s.append(d.get("department")).append(',')
                    .append(d.get("filed")).append(',')
                    .append(d.get("resolved")).append(',')
                    .append(d.get("slaPercent")).append('\n');
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=department-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(s.toString().getBytes(StandardCharsets.UTF_8));
    }

    private long count(List<MetricEvent> a, String t) {
        return a.stream()
                .filter(e -> t.equals(e.getEventType()))
                .count();
    }

    private BigDecimal sum(List<MetricEvent> a, String t) {
        return a.stream()
                .filter(e -> t.equals(e.getEventType()) && e.getAmount() != null)
                .map(MetricEvent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private double round(double n) {
        return Math.round(n * 100.0) / 100.0;
    }
}
