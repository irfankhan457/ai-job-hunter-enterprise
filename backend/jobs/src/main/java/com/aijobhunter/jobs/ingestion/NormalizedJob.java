package com.aijobhunter.jobs.ingestion;

import java.time.Instant;

public record NormalizedJob(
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
        String rawPayload
) {
}
