package com.aijobhunter.resumeoptimizer.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizeRequest;
import com.aijobhunter.resumeoptimizer.application.mapper.ResumeOptimizerMapper;
import com.aijobhunter.resumeoptimizer.application.pipeline.ResumeOptimizationEngine;
import com.aijobhunter.resumeoptimizer.application.pipeline.ResumeScoreEngine;
import com.aijobhunter.resumeoptimizer.application.port.JobQueryPort;
import com.aijobhunter.resumeoptimizer.application.port.JobSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.OptimizationAIPort;
import com.aijobhunter.resumeoptimizer.application.port.OptimizationAIPort.Enrichment;
import com.aijobhunter.resumeoptimizer.application.port.OptimizationRepositoryPort;
import com.aijobhunter.resumeoptimizer.application.port.ProfileQueryPort;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.SkillSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ResumeExportPort;
import com.aijobhunter.resumeoptimizer.domain.model.ExportFormat;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizationStatus;
import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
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
class ResumeOptimizerApplicationServiceTest {

    @Mock
    ProfileQueryPort profileQueryPort;

    @Mock
    JobQueryPort jobQueryPort;

    @Mock
    OptimizationAIPort optimizationAIPort;

    @Mock
    ResumeExportPort exportPort;

    @Mock
    OptimizationRepositoryPort repository;

    ResumeOptimizerApplicationService service;

    UserPrincipal principal;
    UUID profileId;
    UUID jobId;

    @BeforeEach
    void setUp() {
        ObjectMapper om = new ObjectMapper().findAndRegisterModules();
        service = new ResumeOptimizerApplicationService(
                profileQueryPort,
                jobQueryPort,
                new ResumeOptimizationEngine(new ResumeScoreEngine()),
                optimizationAIPort,
                exportPort,
                repository,
                new ResumeOptimizerMapper(om));
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@example.com", "n/a", true, Set.of("CANDIDATE", "MEMBER"));
        profileId = UUID.randomUUID();
        jobId = UUID.randomUUID();
    }

    @Test
    void optimizePersistsSnapshotAndDoesNotRequireProfileMutation() {
        ProfileSnapshot profile = new ProfileSnapshot(
                profileId,
                "Alex",
                "Engineer",
                "Builds things",
                "a@x.com",
                null,
                "Remote",
                List.of(new SkillSnapshot("Java")),
                List.of(),
                List.of());
        JobSnapshot job = new JobSnapshot(
                jobId, "Backend Engineer", "Acme", "Java Spring PostgreSQL Docker", "backend engineer", List.of("java", "spring", "postgresql"));

        when(profileQueryPort.getProfile(principal, profileId)).thenReturn(profile);
        when(jobQueryPort.findJob(principal.getTenantId(), jobId)).thenReturn(Optional.of(job));
        when(repository.nextVersionNumber(principal.getTenantId(), profileId, jobId)).thenReturn(1);
        when(optimizationAIPort.enrich(any(), any(), any()))
                .thenReturn(new Enrichment(
                        Optional.of("AI summary for the role."),
                        Optional.of("AI explanation."),
                        "resume.optimizer.enrich",
                        "1.0.0",
                        "stub",
                        "req-1",
                        12,
                        "ai.enrich provider=stub"));
        when(exportPort.export(any(), eq(ExportFormat.MARKDOWN))).thenReturn("# Alex\n");
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.optimize(
                principal, profileId, jobId, new OptimizeRequest(ExportFormat.MARKDOWN, null));

        assertEquals(profileId, response.profileId());
        assertEquals(jobId, response.jobId());
        assertEquals(1, response.versionNumber());
        assertTrue(response.scores().scoreAfter() >= 0);
        assertEquals("stub", response.aiProvider());
        assertEquals("# Alex\n", response.exportPayload());

        ArgumentCaptor<ResumeOptimizationRecord> captor = ArgumentCaptor.forClass(ResumeOptimizationRecord.class);
        verify(repository).save(captor.capture());
        assertEquals(OptimizationStatus.SUCCEEDED, captor.getValue().getStatus());
        assertEquals(1, captor.getValue().getVersionNumber());
        verify(repository).saveAudit(any());
    }
}
