package com.aijobhunter.jobintelligence.application.dto;

import com.aijobhunter.jobintelligence.domain.model.JobFamily;
import com.aijobhunter.jobintelligence.domain.model.JobSeniority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class JobIntelligenceDtos {

    private JobIntelligenceDtos() {
    }

    public record CreateJobRequest(
            @NotBlank @Size(max = 400) String title,
            @NotBlank @Size(max = 300) String company,
            @Size(max = 300) String location,
            @NotBlank @Size(max = 50000) String description,
            @Size(max = 1000) String applyUrl,
            @Size(max = 500) String externalId) {
    }

    public record JobResponse(
            UUID id,
            String title,
            String company,
            String location,
            String description,
            String applyUrl,
            String externalId,
            String normalizedTitle,
            List<String> skills,
            Integer salaryMin,
            Integer salaryMax,
            String salaryCurrency,
            Integer experienceYearsMin,
            Integer experienceYearsMax,
            boolean remoteAllowed,
            boolean visaSponsorship,
            JobSeniority seniority,
            JobFamily jobFamily,
            String classificationNotes,
            String contentHash,
            UUID duplicateOfJobId,
            boolean duplicate,
            String aiProvider,
            String promptName,
            String promptVersion,
            Instant createdAt) {
    }

    public record MatchResponse(
            UUID matchId,
            UUID profileId,
            UUID jobId,
            String jobTitle,
            String company,
            double matchScore,
            double priorityScore,
            double interviewProbability,
            int rank,
            List<String> missingSkills,
            List<String> recommendedLearning,
            String explanation,
            String explanationAi,
            Map<String, Double> breakdown,
            String aiProvider) {
    }

    public record MatchBatchResponse(UUID profileId, int jobCount, List<MatchResponse> matches) {
    }
}
