package com.aijobhunter.analyticsdashboard.application.port;

import java.time.Instant;
import java.util.UUID;

public record ApplicationSnapshot(
        UUID id,
        UUID profileId,
        UUID jobId,
        String status,
        UUID resumeOptimizationId,
        Instant nextFollowUpAt,
        Instant nextInterviewAt,
        Instant updatedAt,
        Instant createdAt) {
}
