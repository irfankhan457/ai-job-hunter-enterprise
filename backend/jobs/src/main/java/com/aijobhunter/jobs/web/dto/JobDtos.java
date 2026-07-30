package com.aijobhunter.jobs.web.dto;

import com.aijobhunter.jobs.domain.JobPosting;
import com.aijobhunter.jobs.domain.JobSource;
import com.aijobhunter.jobs.domain.JobSourceStatus;
import com.aijobhunter.jobs.domain.JobSourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class JobDtos {

    private JobDtos() {
    }

    public record CreateSourceRequest(
            @NotBlank @Size(max = 200) String name,
            @NotNull JobSourceType type,
            String configJson
    ) {
    }

    public record SourceResponse(
            UUID id,
            String name,
            JobSourceType type,
            JobSourceStatus status,
            String configJson,
            Instant lastSyncedAt,
            String lastError,
            Integer lastImportCount
    ) {
        public static SourceResponse from(JobSource source) {
            return new SourceResponse(
                    source.getId(),
                    source.getName(),
                    source.getType(),
                    source.getStatus(),
                    source.getConfigJson(),
                    source.getLastSyncedAt(),
                    source.getLastError(),
                    source.getLastImportCount());
        }
    }

    public record CreateJobRequest(
            String externalId,
            @NotBlank @Size(max = 400) String title,
            @NotBlank @Size(max = 300) String company,
            @Size(max = 300) String location,
            boolean remoteAllowed,
            String seniority,
            String employmentType,
            Integer salaryMin,
            Integer salaryMax,
            String salaryCurrency,
            @NotBlank String description,
            String applyUrl,
            String skillsText
    ) {
    }

    public record ImportPayloadRequest(
            @NotBlank String format,
            @NotBlank String content,
            UUID sourceId
    ) {
    }

    public record ImportResultResponse(int created, int updated, int skipped, int totalProcessed) {
    }

    public record JobResponse(
            UUID id,
            UUID sourceId,
            String externalId,
            String title,
            String company,
            String location,
            boolean remoteAllowed,
            String seniority,
            String employmentType,
            Integer salaryMin,
            Integer salaryMax,
            String salaryCurrency,
            String description,
            String applyUrl,
            String skillsText,
            Instant postedAt,
            Instant createdAt
    ) {
        public static JobResponse from(JobPosting job) {
            return new JobResponse(
                    job.getId(),
                    job.getSourceId(),
                    job.getExternalId(),
                    job.getTitle(),
                    job.getCompany(),
                    job.getLocation(),
                    job.isRemoteAllowed(),
                    job.getSeniority(),
                    job.getEmploymentType(),
                    job.getSalaryMin(),
                    job.getSalaryMax(),
                    job.getSalaryCurrency(),
                    job.getDescription(),
                    job.getApplyUrl(),
                    job.getSkillsText(),
                    job.getPostedAt(),
                    job.getCreatedAt());
        }
    }
}
