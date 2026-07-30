package com.aijobhunter.applications.web.dto;

import com.aijobhunter.applications.domain.ApplicationStage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * HTTP transport DTOs (driving adapter boundary). Not used by domain/application layers.
 */
public final class ApplicationDtos {

    private ApplicationDtos() {
    }

    public record CreateApplicationRequest(@NotNull UUID jobId, String notes) {
    }

    public record TransitionRequest(@NotBlank String stage, String notes) {
    }

    public record UpdateApplicationRequest(String notes, UUID resumeDocumentId, UUID coverLetterDocumentId) {
    }

    public record ApplicationResponse(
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

    public record EventResponse(
            UUID id,
            ApplicationStage fromStage,
            ApplicationStage toStage,
            String note,
            UUID actorUserId,
            Instant createdAt
    ) {
    }

    public record PipelineSummary(Map<String, Long> countsByStage) {
    }
}
