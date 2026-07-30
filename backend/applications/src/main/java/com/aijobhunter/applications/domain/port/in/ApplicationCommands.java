package com.aijobhunter.applications.domain.port.in;

import com.aijobhunter.applications.domain.ApplicationStage;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Application-layer command/query models for the applications inbound port.
 * Kept free of HTTP/Jackson annotations so domain stays framework-agnostic.
 */
public final class ApplicationCommands {

    private ApplicationCommands() {
    }

    public record CreateCommand(UUID jobId, String notes) {
    }

    public record TransitionCommand(String stage, String notes) {
    }

    public record UpdateCommand(String notes, UUID resumeDocumentId, UUID coverLetterDocumentId) {
    }

    public record ApplicationView(
            UUID id,
            UUID profileId,
            UUID jobId,
            ApplicationStage stage,
            String notes,
            Instant appliedAt,
            UUID resumeDocumentId,
            UUID coverLetterDocumentId,
            String jobTitle,
            String company,
            String location,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record TimelineView(
            UUID id,
            ApplicationStage fromStage,
            ApplicationStage toStage,
            String note,
            UUID actorUserId,
            Instant createdAt
    ) {
    }

    public record PipelineView(Map<String, Long> countsByStage) {
    }
}
