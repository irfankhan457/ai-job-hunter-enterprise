package com.aijobhunter.companyintelligence.infrastructure.job;

import com.aijobhunter.companyintelligence.application.port.JobQueryPort;
import com.aijobhunter.companyintelligence.application.port.JobSnapshot;
import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Job Intelligence → local {@link JobSnapshot}.
 */
@Component("companyIntelligenceJobQueryAdapter")
public class JobIntelligenceQueryAdapter implements JobQueryPort {

    private final JobRepositoryPort jobRepositoryPort;

    public JobIntelligenceQueryAdapter(JobRepositoryPort jobRepositoryPort) {
        this.jobRepositoryPort = jobRepositoryPort;
    }

    @Override
    public Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId) {
        return jobRepositoryPort
                .findJob(tenantId, jobId)
                .map(j -> new JobSnapshot(j.getId(), j.getTitle(), j.getCompany()));
    }
}
