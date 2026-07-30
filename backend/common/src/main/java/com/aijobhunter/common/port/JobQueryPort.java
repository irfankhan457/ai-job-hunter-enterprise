package com.aijobhunter.common.port;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Read model for job postings consumed by matching and applications.
 */
public interface JobQueryPort {

    JobSnapshot require(UUID tenantId, UUID jobId);

    List<JobSnapshot> listActive(UUID tenantId);

    /**
     * Batch load jobs by id for list endpoints (avoids N+1).
     * Missing ids are omitted from the map.
     */
    Map<UUID, JobSnapshot> findByIds(UUID tenantId, Collection<UUID> jobIds);

    record JobSnapshot(
            UUID id,
            UUID tenantId,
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
            String skillsText,
            String applyUrl
    ) {
        public String toMatchText() {
            return String.join(
                    "\n",
                    title,
                    company,
                    location == null ? "" : location,
                    seniority == null ? "" : seniority,
                    skillsText == null ? "" : skillsText,
                    description == null ? "" : description);
        }

        public String toContextText() {
            return """
                    Title: %s
                    Company: %s
                    Location: %s
                    Remote: %s
                    Seniority: %s
                    Skills: %s
                    Description:
                    %s
                    """.formatted(
                    title,
                    company,
                    location == null ? "" : location,
                    remoteAllowed,
                    seniority == null ? "" : seniority,
                    skillsText == null ? "" : skillsText,
                    description == null ? "" : description);
        }
    }
}
