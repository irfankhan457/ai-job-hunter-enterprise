package com.aijobhunter.interviewintelligence.infrastructure.job;

import com.aijobhunter.interviewintelligence.application.port.JobQueryPort;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Job Intelligence entity → local {@link JobSnapshot}.
 */
@Component("interviewIntelligenceJobQueryAdapter")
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

    private JobSnapshot toSnapshot(JobPosting j) {
        String seniority = j.getSeniority() == null ? null : j.getSeniority().name();
        return new JobSnapshot(
                j.getId(),
                j.getTitle(),
                j.getCompany(),
                j.getLocation(),
                j.getDescription(),
                seniority,
                readSkills(j.getSkillsJson()));
    }

    private List<String> readSkills(String skillsJson) {
        if (skillsJson == null || skillsJson.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(skillsJson, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}
