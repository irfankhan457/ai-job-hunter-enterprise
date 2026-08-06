package com.aijobhunter.aicareercoach.infrastructure.job;

import com.aijobhunter.aicareercoach.application.port.acl.JobQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.JobSnapshot;
import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component("aiCareerCoachJobQueryAdapter")
public class JobIntelligenceQueryAdapter implements JobQueryPort {

    private final JobRepositoryPort jobRepositoryPort;

    public JobIntelligenceQueryAdapter(JobRepositoryPort jobRepositoryPort) {
        this.jobRepositoryPort = jobRepositoryPort;
    }

    @Override
    public Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId) {
        return jobRepositoryPort.findJob(tenantId, jobId).map(this::toSnapshot);
    }

    @Override
    public long countActiveJobs(UUID tenantId) {
        return jobRepositoryPort.listActiveJobs(tenantId).size();
    }

    private JobSnapshot toSnapshot(JobPosting j) {
        return new JobSnapshot(j.getId(), j.getTitle(), j.getCompany(), List.of());
    }
}
