package com.aijobhunter.jobs.ingestion;

import com.aijobhunter.jobs.web.dto.JobDtos.CreateJobRequest;
import java.time.Instant;
import java.util.List;

public final class ManualJobParser {

    private ManualJobParser() {
    }

    public static NormalizedJob fromRequest(CreateJobRequest request) {
        return new NormalizedJob(
                request.externalId(),
                request.title().trim(),
                request.company().trim(),
                blankToNull(request.location()),
                request.remoteAllowed(),
                blankToNull(request.seniority()),
                blankToNull(request.employmentType()),
                request.salaryMin(),
                request.salaryMax(),
                blankToNull(request.salaryCurrency()),
                request.description().trim(),
                blankToNull(request.applyUrl()),
                blankToNull(request.skillsText()),
                Instant.now(),
                null);
    }

    public static List<NormalizedJob> singleton(CreateJobRequest request) {
        return List.of(fromRequest(request));
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
