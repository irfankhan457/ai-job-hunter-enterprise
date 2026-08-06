package com.aijobhunter.coverletterintelligence.infrastructure.job;

import com.aijobhunter.coverletterintelligence.application.port.acl.JobQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Job Intelligence → local {@link JobSnapshot}.
 */
@Component("coverLetterJobQueryAdapter")
public class JobIntelligenceQueryAdapter implements JobQueryPort {

    private final JobRepositoryPort jobRepositoryPort;
    private final ObjectMapper objectMapper;

    public JobIntelligenceQueryAdapter(JobRepositoryPort jobRepositoryPort, ObjectMapper objectMapper) {
        this.jobRepositoryPort = jobRepositoryPort;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId) {
        return jobRepositoryPort.findJob(tenantId, jobId).map(j -> new JobSnapshot(
                j.getId(), j.getTitle(), j.getCompany(), parseSkills(j.getSkillsJson())));
    }

    private List<String> parseSkills(String skillsJson) {
        if (skillsJson == null || skillsJson.isBlank()) {
            return List.of();
        }
        try {
            List<String> list = objectMapper.readValue(skillsJson, new TypeReference<>() {});
            return list == null ? List.of() : list;
        } catch (Exception e) {
            return List.of();
        }
    }
}
