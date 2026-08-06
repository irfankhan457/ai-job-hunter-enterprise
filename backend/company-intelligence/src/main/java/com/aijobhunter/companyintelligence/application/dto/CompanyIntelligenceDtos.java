package com.aijobhunter.companyintelligence.application.dto;

import com.aijobhunter.companyintelligence.domain.model.CompanySize;
import com.aijobhunter.companyintelligence.domain.model.HiringStatus;
import com.aijobhunter.companyintelligence.domain.model.InterviewDifficulty;
import com.aijobhunter.companyintelligence.domain.model.WorkModel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CompanyIntelligenceDtos {

    private CompanyIntelligenceDtos() {
    }

    public record CreateCompanyRequest(
            @NotBlank @Size(max = 300) String name,
            @Size(max = 300) String domain,
            @Size(max = 120) String industry,
            CompanySize companySize,
            @Size(max = 300) String headquarters,
            List<@Size(max = 200) String> officeLocations,
            List<@Size(max = 120) String> technologyStack,
            List<@Size(max = 300) String> hiringTrends,
            HiringStatus hiringStatus,
            Integer salaryMin,
            Integer salaryMax,
            @Size(max = 8) String salaryCurrency,
            List<@Size(max = 200) String> benefits,
            WorkModel workModel,
            Boolean visaSponsorship,
            InterviewDifficulty interviewDifficulty,
            List<@Size(max = 400) String> interviewProcess,
            @Size(max = 8000) String cultureNotes,
            List<@Size(max = 200) String> cultureThemes,
            @Size(max = 1000) String websiteUrl,
            @Size(max = 8000) String description,
            @Size(max = 4000) String userNotesSummary) {
    }

    public record UpdateCompanyRequest(
            @Size(max = 300) String name,
            @Size(max = 300) String domain,
            @Size(max = 120) String industry,
            CompanySize companySize,
            @Size(max = 300) String headquarters,
            List<@Size(max = 200) String> officeLocations,
            List<@Size(max = 120) String> technologyStack,
            List<@Size(max = 300) String> hiringTrends,
            HiringStatus hiringStatus,
            Integer salaryMin,
            Integer salaryMax,
            @Size(max = 8) String salaryCurrency,
            List<@Size(max = 200) String> benefits,
            WorkModel workModel,
            Boolean visaSponsorship,
            InterviewDifficulty interviewDifficulty,
            List<@Size(max = 400) String> interviewProcess,
            @Size(max = 8000) String cultureNotes,
            List<@Size(max = 200) String> cultureThemes,
            @Size(max = 1000) String websiteUrl,
            @Size(max = 8000) String description,
            @Size(max = 4000) String userNotesSummary) {
    }

    public record CompanyResponse(
            UUID id,
            String name,
            String domain,
            String industry,
            CompanySize companySize,
            String headquarters,
            List<String> officeLocations,
            List<String> technologyStack,
            List<String> hiringTrends,
            HiringStatus hiringStatus,
            Integer salaryMin,
            Integer salaryMax,
            String salaryCurrency,
            List<String> benefits,
            WorkModel workModel,
            boolean visaSponsorship,
            InterviewDifficulty interviewDifficulty,
            List<String> interviewProcess,
            String cultureNotes,
            List<String> cultureThemes,
            String websiteUrl,
            String description,
            String userNotesSummary,
            String aiSummary,
            String aiRiskAssessment,
            String aiHiringInsights,
            Double aiConfidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            Instant aiGeneratedAt,
            boolean onWatchlist,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record CompanySummaryResponse(
            UUID id,
            String name,
            String domain,
            String industry,
            CompanySize companySize,
            HiringStatus hiringStatus,
            WorkModel workModel,
            boolean onWatchlist,
            Instant updatedAt) {
    }

    public record AiInsightsResponse(
            UUID companyId,
            String aiSummary,
            String aiRiskAssessment,
            String aiHiringInsights,
            Double aiConfidence,
            String aiProvider,
            String promptName,
            String promptVersion,
            Instant aiGeneratedAt) {
    }

    public record CreateNoteRequest(@NotBlank @Size(max = 8000) String body) {
    }

    public record NoteResponse(
            UUID id, UUID companyId, UUID authorUserId, String body, Instant createdAt, Instant updatedAt) {
    }

    public record LinkJobResponse(UUID companyId, UUID jobId, String jobTitle, Instant linkedAt) {
    }

    public record LinkApplicationResponse(
            UUID companyId, UUID applicationId, UUID jobId, String status, Instant linkedAt) {
    }
}
