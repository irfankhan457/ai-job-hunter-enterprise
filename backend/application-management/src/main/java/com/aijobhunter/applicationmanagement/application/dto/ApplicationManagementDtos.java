package com.aijobhunter.applicationmanagement.application.dto;

import com.aijobhunter.applicationmanagement.domain.model.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ApplicationManagementDtos {

    private ApplicationManagementDtos() {
    }

    public record CreateApplicationRequest(
            @NotNull UUID profileId,
            @NotNull UUID jobId,
            UUID resumeOptimizationId,
            UUID coverLetterRef,
            @Size(max = 200) String recruiterName,
            @Size(max = 320) String recruiterEmail,
            @Size(max = 64) String recruiterPhone,
            @Size(max = 300) String recruiterCompany,
            @Size(max = 4000) String initialNote,
            Instant followUpAt,
            InterviewDto interview,
            OfferDto offer) {
    }

    public record StatusUpdateRequest(
            @NotNull ApplicationStatus status,
            @Size(max = 4000) String reason,
            InterviewDto interview,
            OfferDto offer,
            RecruiterDto recruiter,
            Instant followUpAt,
            @Size(max = 4000) String note) {
    }

    public record InterviewDto(
            String interviewType,
            Instant scheduledAt,
            String location,
            String interviewers,
            String outcome,
            String notes,
            String status) {
    }

    public record OfferDto(BigDecimal amount, String currency, Instant deadline, String notes) {
    }

    public record RecruiterDto(String name, String email, String phone, String company) {
    }

    public record NoteDto(UUID id, UUID authorUserId, String body, Instant createdAt) {
    }

    public record FollowUpDto(
            UUID id, Instant dueAt, String reminderType, String message, boolean completed, Instant completedAt) {
    }

    public record InterviewResponse(
            UUID id,
            String interviewType,
            Instant scheduledAt,
            String location,
            String interviewers,
            String outcome,
            String notes,
            String status) {
    }

    public record TimelineDto(
            UUID id,
            String eventType,
            String fromStatus,
            String toStatus,
            String detail,
            UUID actorUserId,
            Instant createdAt) {
    }

    public record ActivityDto(
            UUID id, String activityType, String summary, String payloadJson, UUID actorUserId, Instant createdAt) {
    }

    public record ApplicationResponse(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            UUID profileId,
            UUID jobId,
            UUID resumeOptimizationId,
            UUID coverLetterRef,
            ApplicationStatus status,
            int statusVersion,
            long rowVersion,
            String titleSnapshot,
            String companySnapshot,
            String recruiterName,
            String recruiterEmail,
            String recruiterPhone,
            String recruiterCompany,
            Instant appliedAt,
            int interviewCount,
            Instant nextInterviewAt,
            Instant nextFollowUpAt,
            BigDecimal offerAmount,
            String offerCurrency,
            Instant offerDeadline,
            String offerNotes,
            String rejectionReason,
            Instant rejectedAt,
            String withdrawalReason,
            Instant withdrawnAt,
            List<NoteDto> notes,
            List<InterviewResponse> interviews,
            List<FollowUpDto> followUps,
            List<TimelineDto> timeline,
            List<ActivityDto> activityHistory,
            Map<String, Object> metrics,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record ApplicationSummaryResponse(
            UUID id,
            UUID profileId,
            UUID jobId,
            ApplicationStatus status,
            String titleSnapshot,
            String companySnapshot,
            Instant nextFollowUpAt,
            Instant nextInterviewAt,
            Instant updatedAt) {
    }

    public record DashboardResponse(
            long totalApplications,
            Map<String, Long> countsByStatus,
            long openFollowUps,
            long upcomingInterviews,
            long offers,
            long rejections,
            long withdrawals,
            List<ApplicationSummaryResponse> recent,
            List<ApplicationSummaryResponse> needingFollowUp,
            Map<String, Object> metrics) {
    }
}
