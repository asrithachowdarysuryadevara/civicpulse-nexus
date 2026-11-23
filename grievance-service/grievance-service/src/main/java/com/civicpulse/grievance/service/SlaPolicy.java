
package com.civicpulse.grievance.service;

import com.civicpulse.grievance.entity.GrievanceCategory;
import com.civicpulse.grievance.entity.Severity;
import java.time.LocalDateTime;
import java.time.Duration;

public class SlaPolicy {

    public static int slaHours(
            GrievanceCategory category, Severity severity) {

        return (int) Math.ceil(
                category.getBaseSlaHours() * severity.getSlaMultiplier());
    }

    public static LocalDateTime dueAt(
            LocalDateTime createdAt, int hours) {

        return createdAt.plusHours(hours);
    }

    public long hoursRemaining(LocalDateTime dueAt) {
        return Duration.between(
                LocalDateTime.now(), dueAt).toHours();
    }

    public String getSlaStatus(
            LocalDateTime dueAt, boolean breached) {

        if (breached) {
            return "BREACHED";
        }

        if (dueAt.isBefore(LocalDateTime.now())) {
            return "OVERDUE";
        }

        return "ON_TRACK";
    }
}
