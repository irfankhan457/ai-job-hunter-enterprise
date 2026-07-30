package com.aijobhunter.jobs.infrastructure;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.JobQueryPort;
import com.aijobhunter.jobs.domain.JobPosting;
import com.aijobhunter.jobs.repo.JobPostingRepository;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JobQueryAdapter implements JobQueryPort {

    private final JobPostingRepository postingRepository;

    public JobQueryAdapter(JobPostingRepository postingRepository) {
        this.postingRepository = postingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public JobSnapshot require(UUID tenantId, UUID jobId) {
        JobPosting job = postingRepository
                .findByIdAndTenantIdAndDeletedAtIsNull(jobId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Job not found"));
        return toSnapshot(job);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobSnapshot> listActive(UUID tenantId) {
        return postingRepository.findByTenantIdAndActiveTrueAndDeletedAtIsNull(tenantId).stream()
                .map(JobQueryAdapter::toSnapshot)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, JobSnapshot> findByIds(UUID tenantId, Collection<UUID> jobIds) {
        if (jobIds == null || jobIds.isEmpty()) {
            return Map.of();
        }
        return postingRepository.findByTenantIdAndIdInAndDeletedAtIsNull(tenantId, jobIds).stream()
                .map(JobQueryAdapter::toSnapshot)
                .collect(Collectors.toMap(JobSnapshot::id, Function.identity(), (a, b) -> a));
    }

    private static JobSnapshot toSnapshot(JobPosting job) {
        return new JobSnapshot(
                job.getId(),
                job.getTenantId(),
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
                job.getSkillsText(),
                job.getApplyUrl());
    }
}
