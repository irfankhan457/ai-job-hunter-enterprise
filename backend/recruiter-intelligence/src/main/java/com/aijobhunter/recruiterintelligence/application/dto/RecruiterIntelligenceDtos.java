package com.aijobhunter.recruiterintelligence.application.dto;

import com.aijobhunter.recruiterintelligence.domain.model.CommunicationChannel;
import com.aijobhunter.recruiterintelligence.domain.model.CommunicationDirection;
import com.aijobhunter.recruiterintelligence.domain.model.FollowUpStatus;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterPriority;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class RecruiterIntelligenceDtos {

    private RecruiterIntelligenceDtos() {
    }

    public record CreateRecruiterRequest(
            @NotBlank @Size(max = 300) String fullName,
            @Size(max = 320) String email,
            @Size(max = 64) String phone,
            @Size(max = 1000) String linkedinUrl,
            @Size(max = 300) String title,
            UUID companyId,
            RecruiterStatus status,
            RecruiterPriority priority,
            List<@Size(max = 64) String> tags,
            @Min(0) @Max(100) Double relationshipScore,
            @Min(1) @Max(5) Integer rating,
            Instant nextFollowUpAt,
            @Size(max = 4000) String notesSummary) {
    }

    public record UpdateRecruiterRequest(
            @Size(max = 300) String fullName,
            @Size(max = 320) String email,
            @Size(max = 64) String phone,
            @Size(max = 1000) String linkedinUrl,
            @Size(max = 300) String title,
            UUID companyId,
            Boolean clearCompany,
            RecruiterStatus status,
            RecruiterPriority priority,
            List<@Size(max = 64) String> tags,
            @Min(0) @Max(100) Double relationshipScore,
            @Min(1) @Max(5) Integer rating,
            Instant nextFollowUpAt,
            @Size(max = 4000) String notesSummary) {
    }

    public record RecruiterResponse(
            UUID id,
            String fullName,
            String email,
            String phone,
            String linkedinUrl,
            String title,
            UUID companyId,
            String companyName,
            RecruiterStatus status,
            RecruiterPriority priority,
            List<String> tags,
            double relationshipScore,
            Integer rating,
            Instant lastContactedAt,
            Instant nextFollowUpAt,
            String notesSummary,
            String aiSummary,
            String communicationInsights,
            Double aiConfidence,
            String aiProvider,
            boolean favorite,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record RecruiterSummaryResponse(
            UUID id,
            String fullName,
            String email,
            String title,
            UUID companyId,
            String companyName,
            RecruiterStatus status,
            RecruiterPriority priority,
            double relationshipScore,
            Integer rating,
            Instant nextFollowUpAt,
            boolean favorite,
            Instant updatedAt) {
    }

    public record AiInsightsResponse(
            UUID recruiterId,
            String aiSummary,
            String communicationInsights,
            Double aiConfidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            Instant aiGeneratedAt) {
    }

    public record CreateNoteRequest(@NotBlank @Size(max = 8000) String body) {
    }

    public record NoteResponse(
            UUID id, UUID recruiterId, UUID authorUserId, String body, Instant createdAt) {
    }

    public record CreateCommunicationRequest(
            @NotNull CommunicationChannel channel,
            @NotNull CommunicationDirection direction,
            @Size(max = 500) String subject,
            @Size(max = 8000) String body,
            Instant occurredAt,
            UUID applicationId) {
    }

    public record CommunicationResponse(
            UUID id,
            UUID recruiterId,
            CommunicationChannel channel,
            CommunicationDirection direction,
            String subject,
            String body,
            Instant occurredAt,
            UUID applicationId,
            Instant createdAt) {
    }

    public record CreateFollowUpRequest(
            @NotNull Instant dueAt, Instant reminderAt, @Size(max = 4000) String message) {
    }

    public record UpdateFollowUpRequest(
            Instant dueAt, Instant reminderAt, FollowUpStatus status, @Size(max = 4000) String message) {
    }

    public record FollowUpResponse(
            UUID id,
            UUID recruiterId,
            Instant dueAt,
            Instant reminderAt,
            String message,
            FollowUpStatus status,
            Instant completedAt,
            Instant createdAt) {
    }

    public record LinkApplicationResponse(
            UUID recruiterId, UUID applicationId, UUID jobId, String status, Instant linkedAt) {
    }

    public record AnalyticsResponse(
            long totalRecruiters,
            long activeRecruiters,
            long favorites,
            long openFollowUps,
            double averageRelationshipScore,
            long totalCommunicationsSampled) {
    }
}
