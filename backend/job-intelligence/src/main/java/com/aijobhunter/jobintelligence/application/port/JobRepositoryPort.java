package com.aijobhunter.jobintelligence.application.port;

import com.aijobhunter.jobintelligence.domain.model.JobAiAuditEntry;
import com.aijobhunter.jobintelligence.domain.model.JobMatch;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface JobRepositoryPort {

    JobPosting saveJob(JobPosting job);

    Optional<JobPosting> findJob(UUID tenantId, UUID jobId);

    /**
     * Batch load jobs by id (avoids N+1 on match list endpoints).
     */
    Map<UUID, JobPosting> findJobsByIds(UUID tenantId, Collection<UUID> jobIds);

    Optional<JobPosting> findByContentHash(UUID tenantId, String contentHash);

    List<JobPosting> listActiveJobs(UUID tenantId);

    JobMatch saveMatch(JobMatch match);

    List<JobMatch> saveMatches(Collection<JobMatch> matches);

    void deleteMatchesForProfile(UUID tenantId, UUID profileId);

    List<JobMatch> listMatches(UUID tenantId, UUID profileId);

    void saveAudit(JobAiAuditEntry entry);
}
