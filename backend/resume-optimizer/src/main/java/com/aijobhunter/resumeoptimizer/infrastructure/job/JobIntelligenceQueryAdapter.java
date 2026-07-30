package com.aijobhunter.resumeoptimizer.infrastructure.job;

import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import com.aijobhunter.resumeoptimizer.application.port.JobQueryPort;
import com.aijobhunter.resumeoptimizer.application.port.JobSnapshot;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Job Intelligence entity → local {@link JobSnapshot}.
 */
@Component("resumeOptimizerJobQueryAdapter")
public class JobIntelligenceQueryAdapter implements JobQueryPort {

    private final JobRepositoryPort jobRepositoryPort;
    private final ObjectMapper objectMapper;

    public JobIntelligenceQueryAdapter(JobRepositoryPort jobRepositoryPort, ObjectMapper objectMapper) {
        this.jobRepositoryPort = jobRepositoryPort;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId) {
        return jobRepositoryPort.findJob(tenantId, jobId).map(this::toSnapshot);
    }

    JobSnapshot toSnapshot(JobPosting job) {
        List<String> skills = List.of();
        if (job.getSkillsJson() != null && !job.getSkillsJson().isBlank()) {
            try {
                skills = objectMapper.readValue(job.getSkillsJson(), new TypeReference<>() {});
            } catch (Exception e) {
                skills = List.of();
            }
        }
        return new JobSnapshot(
                job.getId(),
                job.getTitle(),
                job.getCompany(),
                job.getDescription(),
                job.getNormalizedTitle(),
                skills);
    }
}
