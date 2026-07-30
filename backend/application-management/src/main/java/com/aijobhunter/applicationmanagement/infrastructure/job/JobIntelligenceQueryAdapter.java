package com.aijobhunter.applicationmanagement.infrastructure.job;

import com.aijobhunter.applicationmanagement.application.port.JobQueryPort;
import com.aijobhunter.applicationmanagement.application.port.JobSnapshot;
import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Job Intelligence entity → local {@link JobSnapshot}.
 */
@Component("applicationManagementJobQueryAdapter")
public class JobIntelligenceQueryAdapter implements JobQueryPort {

    private final JobRepositoryPort jobRepositoryPort;

    public JobIntelligenceQueryAdapter(JobRepositoryPort jobRepositoryPort) {
        this.jobRepositoryPort = jobRepositoryPort;
    }

    @Override
    public Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId) {
        return jobRepositoryPort.findJob(tenantId, jobId).map(j -> new JobSnapshot(j.getId(), j.getTitle(), j.getCompany()));
    }
}
