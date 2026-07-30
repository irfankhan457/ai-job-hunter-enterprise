package com.aijobhunter.jobintelligence.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.CreateJobRequest;
import com.aijobhunter.jobintelligence.application.mapper.JobIntelligenceMapper;
import com.aijobhunter.jobintelligence.application.pipeline.JobMatchEngine;
import com.aijobhunter.jobintelligence.application.pipeline.JobNormalizationEngine;
import com.aijobhunter.jobintelligence.application.port.JobIntelligenceAIPort;
import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import com.aijobhunter.jobintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JobIntelligenceApplicationServiceTest {

    @Mock
    JobRepositoryPort repository;
    @Mock
    ProfileQueryPort profileQueryPort;
    @Mock
    JobIntelligenceAIPort aiPort;

    JobIntelligenceApplicationService service;
    UserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new JobIntelligenceApplicationService(
                new JobNormalizationEngine(),
                new JobMatchEngine(),
                repository,
                profileQueryPort,
                aiPort,
                new JobIntelligenceMapper(new ObjectMapper().findAndRegisterModules()),
                5);
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@ex.com", "x", true, Set.of("CANDIDATE"));
    }

    @Test
    void createJobNormalizesAndClassifies() {
        when(repository.findByContentHash(any(), any())).thenReturn(Optional.empty());
        when(aiPort.classify(any()))
                .thenReturn(new JobIntelligenceAIPort.ClassificationResult(
                        "AI notes", "stub", "job.intelligence.classify", "1.0.0", "r1", 10, "ok"));
        when(repository.saveJob(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.createJob(
                principal,
                new CreateJobRequest(
                        "Senior Java Engineer",
                        "Acme",
                        "Remote",
                        "Remote role. Java, Spring, PostgreSQL. $150k-$180k. 5 years experience. Visa sponsorship.",
                        "https://jobs.example/1",
                        "ext-1"));

        assertEquals("Acme", response.company());
        assertTrue(response.skills().contains("java") || response.skills().stream().anyMatch(s -> s.contains("java")));
        assertTrue(response.remoteAllowed());
        assertEquals("stub", response.aiProvider());
        assertTrue(response.salaryMin() != null && response.salaryMin() >= 150000);

        ArgumentCaptor<JobPosting> captor = ArgumentCaptor.forClass(JobPosting.class);
        verify(repository).saveJob(captor.capture());
        assertEquals(principal.getTenantId(), captor.getValue().getTenantId());
        verify(repository).saveAudit(any());
    }
}
