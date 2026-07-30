package com.aijobhunter.applicationmanagement.domain.model;

import java.time.Instant;
import java.util.UUID;

public record InterviewRecord(
        UUID id,
        String interviewType,
        Instant scheduledAt,
        String location,
        String interviewers,
        String outcome,
        String notes,
        String status) {
}
