package com.aijobhunter.jobintelligence.infrastructure.persistence;

import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import com.aijobhunter.jobintelligence.domain.model.JobAiAuditEntry;
import com.aijobhunter.jobintelligence.domain.model.JobMatch;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JobRepositoryAdapter implements JobRepositoryPort {

    private final SpringDataJobPostingRepository jobs;
    private final SpringDataJobMatchRepository matches;
    private final SpringDataJobAiAuditRepository audits;

    public JobRepositoryAdapter(
            SpringDataJobPostingRepository jobs,
            SpringDataJobMatchRepository matches,
            SpringDataJobAiAuditRepository audits) {
        this.jobs = jobs;
        this.matches = matches;
        this.audits = audits;
    }

    @Override
    public JobPosting saveJob(JobPosting job) {
        return jobs.save(job);
    }

    @Override
    public Optional<JobPosting> findJob(UUID tenantId, UUID jobId) {
        return jobs.findByIdAndTenantIdAndDeletedAtIsNull(jobId, tenantId);
    }

    @Override
    public Map<UUID, JobPosting> findJobsByIds(UUID tenantId, Collection<UUID> jobIds) {
        if (jobIds == null || jobIds.isEmpty()) {
            return Map.of();
        }
        Map<UUID, JobPosting> map = new LinkedHashMap<>();
        for (JobPosting job : jobs.findByTenantIdAndIdInAndDeletedAtIsNull(tenantId, jobIds)) {
            map.put(job.getId(), job);
        }
        return map;
    }

    @Override
    public Optional<JobPosting> findByContentHash(UUID tenantId, String contentHash) {
        return jobs.findByTenantIdAndContentHashAndDeletedAtIsNull(tenantId, contentHash);
    }

    @Override
    public List<JobPosting> listActiveJobs(UUID tenantId) {
        return jobs.findByTenantIdAndDeletedAtIsNullOrderByCreatedAtDesc(tenantId);
    }

    @Override
    public JobMatch saveMatch(JobMatch match) {
        return matches.save(match);
    }

    @Override
    public List<JobMatch> saveMatches(Collection<JobMatch> matchList) {
        if (matchList == null || matchList.isEmpty()) {
            return List.of();
        }
        return matches.saveAll(matchList);
    }

    @Override
    @Transactional
    public void deleteMatchesForProfile(UUID tenantId, UUID profileId) {
        matches.softDeleteByProfile(tenantId, profileId, Instant.now());
    }

    @Override
    public List<JobMatch> listMatches(UUID tenantId, UUID profileId) {
        return matches.findByTenantIdAndProfileIdAndDeletedAtIsNullOrderByRankPositionAsc(tenantId, profileId);
    }

    @Override
    public void saveAudit(JobAiAuditEntry entry) {
        audits.save(entry);
    }
}
