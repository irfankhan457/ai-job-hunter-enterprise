package com.aijobhunter.interviewintelligence.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CompanyContextDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CreatePrepRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.UpdatePrepMetadataRequest;
import com.aijobhunter.interviewintelligence.application.mapper.InterviewIntelligenceMapper;
import com.aijobhunter.interviewintelligence.application.pipeline.DeterministicQuestionEngine;
import com.aijobhunter.interviewintelligence.application.pipeline.InterviewQuestionCatalog;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.QuestionEnrichmentResult;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.interviewintelligence.infrastructure.metrics.InMemoryInterviewIntelligenceMetrics;
import org.mockito.Mock;
import com.aijobhunter.interviewintelligence.application.port.JobQueryPort;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.interviewintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.interviewintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.domain.model.ConfidenceLevel;
import com.aijobhunter.interviewintelligence.domain.model.InterviewAiAuditEntry;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.PrepWorkspaceStatus;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import com.aijobhunter.interviewintelligence.domain.model.QuestionEnrichment;
import com.aijobhunter.interviewintelligence.domain.model.QuestionSource;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.port.InterviewAiAuditRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.InterviewPrepRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.MockInterviewRepositoryPort;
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
class InterviewIntelligenceApplicationServiceTest {

    @Mock
    InterviewPrepRepositoryPort prepRepository;
    @Mock
    MockInterviewRepositoryPort mockRepository;
    @Mock
    InterviewAiAuditRepositoryPort auditRepository;
    @Mock
    ProfileQueryPort profileQueryPort;
    @Mock
    JobQueryPort jobQueryPort;
    @Mock
    InterviewAIPort interviewAIPort;
    @Mock
    DomainEventPublisher domainEventPublisher;

    InterviewIntelligenceApplicationService service;
    UserPrincipal principal;
    UUID profileId;
    UUID jobId;

    @BeforeEach
    void setUp() {
        InterviewQuestionCatalog catalog = new InterviewQuestionCatalog();
        service = new InterviewIntelligenceApplicationService(
                prepRepository,
                mockRepository,
                auditRepository,
                profileQueryPort,
                jobQueryPort,
                new InterviewIntelligenceMapper(new ObjectMapper().findAndRegisterModules()),
                new DeterministicQuestionEngine(catalog),
                catalog,
                interviewAIPort,
                new InMemoryInterviewIntelligenceMetrics(),
                domainEventPublisher,
                8,
                5);
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@ex.com", "x", true, Set.of("CANDIDATE"));
        profileId = UUID.randomUUID();
        jobId = UUID.randomUUID();
    }

    @Test
    void createPrepPersistsWorkspace() {
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", 8, List.of("Java")));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "SWE", "Acme", "Remote", "Java Spring", "SENIOR", List.of("java"))));
        when(prepRepository.findActiveByProfileAndJob(principal.getTenantId(), profileId, jobId))
                .thenReturn(Optional.empty());
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.createPrep(
                principal,
                new CreatePrepRequest(
                        profileId, jobId, null, new CompanyContextDto("Acme", "notes"), null));

        assertEquals(profileId, response.profileId());
        assertEquals(jobId, response.jobId());
        assertEquals(PrepWorkspaceStatus.DRAFT, response.status());
        assertEquals("Ada", response.profileDisplayName());
        assertEquals("SWE", response.jobTitle());

        ArgumentCaptor<InterviewPrepWorkspace> captor = ArgumentCaptor.forClass(InterviewPrepWorkspace.class);
        verify(prepRepository).saveWorkspace(captor.capture());
        assertEquals(principal.getUserId(), captor.getValue().getOwnerUserId());
        verify(domainEventPublisher).publishAll(any());
    }

    @Test
    void createPrepConflictsWhenActiveExists() {
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", null, List.of()));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "SWE", "Acme", null, null, null, List.of())));
        when(prepRepository.findActiveByProfileAndJob(principal.getTenantId(), profileId, jobId))
                .thenReturn(Optional.of(new InterviewPrepWorkspace(
                        UUID.randomUUID(),
                        principal.getTenantId(),
                        principal.getUserId(),
                        profileId,
                        jobId,
                        null)));

        assertThrows(
                ApiException.class,
                () -> service.createPrep(principal, new CreatePrepRequest(profileId, jobId, null, null, null)));
    }

    @Test
    void generateQuestionsPersistsDeterministicSet() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                jobId,
                null);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", 7, List.of("java", "spring")));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(
                        jobId, "Senior Java Engineer", "Acme", "Remote", "Spring Boot PostgreSQL", "SENIOR", List.of("java", "spring", "postgresql"))));
        when(prepRepository.listQuestions(principal.getTenantId(), ws.getId())).thenReturn(List.of());
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveQuestions(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.generateQuestions(principal, ws.getId(), null);
        assertTrue(result.generatedCount() > 0);
        assertEquals(result.generatedCount(), result.questions().size());
        assertEquals(ws.getId(), result.workspaceId());
    }

    @Test
    void enrichQuestionsStoresEnrichmentWithoutChangingBody() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                jobId,
                null);
        InterviewQuestion q = new InterviewQuestion(
                UUID.randomUUID(),
                principal.getTenantId(),
                ws.getId(),
                QuestionCategory.ROLE,
                Difficulty.MEDIUM,
                "Original deterministic body",
                QuestionSource.DETERMINISTIC,
                ConfidenceLevel.HIGH,
                1);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.listQuestions(principal.getTenantId(), ws.getId())).thenReturn(List.of(q));
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", 7, List.of("java")));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(
                        jobId, "SWE", "Acme", "Remote", "Java", "SENIOR", List.of("java"))));
        when(prepRepository.findEnrichmentByQuestion(principal.getTenantId(), q.getId()))
                .thenReturn(Optional.empty());
        when(interviewAIPort.enrichQuestion(any()))
                .thenReturn(Optional.of(new QuestionEnrichmentResult(
                        "Clearer wording of same question",
                        List.of("Follow-up 1"),
                        List.of("Hint 1"),
                        List.of("Topic 1"),
                        "Medium because multi-step",
                        "Assess ownership",
                        ConfidenceLevel.MEDIUM,
                        "stub",
                        "interview.intelligence.enrich_question",
                        "1.0.0",
                        "req-1",
                        42)));
        when(auditRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveEnrichment(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));

        var batch = service.enrichQuestions(principal, ws.getId(), null);
        assertEquals(1, batch.enriched());
        assertEquals("Original deterministic body", batch.enrichments().getFirst().originalBody());
        assertEquals("Clearer wording of same question", batch.enrichments().getFirst().improvedWording());
        assertEquals("Original deterministic body", q.getBody());
    }

    @Test
    void generateModelAnswersStoresAnswerWithoutChangingQuestionBody() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                jobId,
                null);
        InterviewQuestion q = new InterviewQuestion(
                UUID.randomUUID(),
                principal.getTenantId(),
                ws.getId(),
                QuestionCategory.BEHAVIORAL,
                Difficulty.MEDIUM,
                "Tell me about a conflict with a teammate.",
                QuestionSource.DETERMINISTIC,
                ConfidenceLevel.HIGH,
                1);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.listQuestions(principal.getTenantId(), ws.getId())).thenReturn(List.of(q));
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", 7, List.of("java")));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(
                        jobId, "SWE", "Acme", "Remote", "Java", "SENIOR", List.of("java"))));
        when(prepRepository.findModelAnswerByQuestion(principal.getTenantId(), q.getId()))
                .thenReturn(Optional.empty());
        when(prepRepository.findEnrichmentByQuestion(principal.getTenantId(), q.getId()))
                .thenReturn(Optional.empty());
        when(interviewAIPort.generateModelAnswer(any()))
                .thenReturn(Optional.of(new com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.ModelAnswerResult(
                        "I worked through a disagreement by aligning on goals...",
                        List.of("Context", "Action", "Result"),
                        List.of("Conflict resolution", "Alignment"),
                        List.of("Blaming teammates"),
                        List.of("What would you do differently?"),
                        90,
                        ConfidenceLevel.MEDIUM,
                        "stub",
                        "interview.intelligence.model_answer",
                        "1.1.0",
                        "req-ma-1",
                        88)));
        when(auditRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveModelAnswer(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));

        var batch = service.generateModelAnswers(principal, ws.getId(), null);
        assertEquals(1, batch.generated());
        assertEquals("Tell me about a conflict with a teammate.", batch.answers().getFirst().questionBody());
        assertTrue(batch.answers().getFirst().body().contains("disagreement"));
        assertEquals(3, batch.answers().getFirst().keyDiscussionPoints().size());
        assertEquals(1, batch.answers().getFirst().commonMistakes().size());
        assertEquals(90, batch.answers().getFirst().suggestedDurationSec());
        assertEquals("Tell me about a conflict with a teammate.", q.getBody());
    }

    @Test
    void submitPracticeEvaluatesWithoutMutatingQuestionOrModelAnswer() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                jobId,
                null);
        InterviewQuestion q = new InterviewQuestion(
                UUID.randomUUID(),
                principal.getTenantId(),
                ws.getId(),
                QuestionCategory.BEHAVIORAL,
                Difficulty.MEDIUM,
                "Original practice question",
                QuestionSource.DETERMINISTIC,
                ConfidenceLevel.HIGH,
                1);
        com.aijobhunter.interviewintelligence.domain.model.ModelAnswer model =
                new com.aijobhunter.interviewintelligence.domain.model.ModelAnswer(
                        UUID.randomUUID(),
                        principal.getTenantId(),
                        q.getId(),
                        ws.getId(),
                        "Ideal model narrative",
                        ConfidenceLevel.HIGH);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.findQuestion(principal.getTenantId(), q.getId())).thenReturn(Optional.of(q));
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", 7, List.of("java")));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(
                        jobId, "SWE", "Acme", "Remote", "Java", "SENIOR", List.of("java"))));
        when(prepRepository.findModelAnswerByQuestion(principal.getTenantId(), q.getId()))
                .thenReturn(Optional.of(model));
        when(prepRepository.findEnrichmentByQuestion(principal.getTenantId(), q.getId()))
                .thenReturn(Optional.empty());
        when(interviewAIPort.critiquePracticeAnswer(any()))
                .thenReturn(Optional.of(new com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.PracticeCritiqueResult(
                        82,
                        80,
                        78,
                        85,
                        "Strong structure",
                        List.of("Clear narrative"),
                        List.of("Add metrics"),
                        List.of("Trade-offs"),
                        List.of("Quantify impact"),
                        List.of("Practice with STAR"),
                        ConfidenceLevel.MEDIUM,
                        "stub",
                        "interview.intelligence.critique_answer",
                        "1.0.0",
                        "req-c1",
                        50)));
        when(auditRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.savePracticeAnswer(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));

        var eval = service.submitPracticeAnswer(
                principal,
                ws.getId(),
                q.getId(),
                new com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SubmitPracticeRequest(
                        "I facilitated alignment and closed the conflict with measurable outcomes.",
                        true));
        assertEquals(82.0, eval.overallScore());
        assertEquals("Original practice question", eval.questionBody());
        assertEquals(1, eval.strengths().size());
        assertEquals("Original practice question", q.getBody());
        assertEquals("Ideal model narrative", model.getBody());
    }

    @Test
    void deleteArchivesWorkspace() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                jobId,
                null);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));

        service.deletePrep(principal, ws.getId());

        ArgumentCaptor<InterviewPrepWorkspace> captor = ArgumentCaptor.forClass(InterviewPrepWorkspace.class);
        verify(prepRepository).saveWorkspace(captor.capture());
        assertEquals(PrepWorkspaceStatus.ARCHIVED, captor.getValue().getStatus());
        assertTrue(captor.getValue().isDeleted());
    }

    @Test
    void updateMetadataStoresJson() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                jobId,
                null);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", null, List.of()));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "SWE", "Acme", null, null, null, List.of())));

        var response = service.updateMetadata(
                principal,
                ws.getId(),
                new UpdatePrepMetadataRequest(new CompanyContextDto("Acme", "culture"), null));

        assertEquals("Acme", response.companyContext().name());
    }
}
