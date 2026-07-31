package com.aijobhunter.interviewintelligence.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.UpdateLearningItemRequest;
import com.aijobhunter.interviewintelligence.application.mapper.InterviewIntelligenceMapper;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.LearningPlanAssistResult;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.interviewintelligence.infrastructure.metrics.InMemoryInterviewIntelligenceMetrics;
import com.aijobhunter.interviewintelligence.application.port.JobQueryPort;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.interviewintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.interviewintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.interviewintelligence.application.service.LearningIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.domain.model.ConfidenceLevel;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.LearningItemStatus;
import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockMode;
import com.aijobhunter.interviewintelligence.domain.model.PracticeAnswer;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import com.aijobhunter.interviewintelligence.domain.model.QuestionSource;
import com.aijobhunter.interviewintelligence.domain.port.InterviewAiAuditRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.InterviewPrepRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.MockInterviewRepositoryPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LearningIntelligenceApplicationServiceTest {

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

    LearningIntelligenceApplicationService service;
    UserPrincipal principal;
    UUID profileId;
    UUID jobId;

    @BeforeEach
    void setUp() {
        service = new LearningIntelligenceApplicationService(
                prepRepository,
                mockRepository,
                auditRepository,
                profileQueryPort,
                jobQueryPort,
                interviewAIPort,
                new InterviewIntelligenceMapper(new ObjectMapper().findAndRegisterModules()),
                new ObjectMapper(),
                new InMemoryInterviewIntelligenceMetrics(),
                domainEventPublisher);
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@ex.com", "x", true, Set.of("CANDIDATE"));
        profileId = UUID.randomUUID();
        jobId = UUID.randomUUID();
    }

    @Test
    void generatePlanFromPracticeGapsAndReadiness() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), profileId, jobId, null);
        InterviewQuestion q = new InterviewQuestion(
                UUID.randomUUID(),
                principal.getTenantId(),
                ws.getId(),
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                "Explain Java concurrency",
                QuestionSource.DETERMINISTIC,
                ConfidenceLevel.HIGH,
                1);

        PracticeAnswer practice = new PracticeAnswer(
                UUID.randomUUID(), principal.getTenantId(), q.getId(), ws.getId(), principal.getUserId(), "short answer");
        practice.applyCritique(
                55.0,
                50.0,
                55.0,
                60.0,
                "Needs depth",
                "{}",
                "[]",
                "[\"shallow depth\"]",
                "[\"thread safety\"]",
                "[\"add examples\"]",
                "[]",
                ConfidenceLevel.MEDIUM,
                "stub",
                "interview.intelligence.critique_answer",
                "1.0.0",
                null,
                null);

        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.listQuestions(principal.getTenantId(), ws.getId())).thenReturn(List.of(q));
        when(prepRepository.listPracticeAnswersByWorkspace(principal.getTenantId(), ws.getId()))
                .thenReturn(List.of(practice));
        when(prepRepository.listModelAnswersForQuestions(any(), any())).thenReturn(List.of());
        when(prepRepository.listWeaknesses(principal.getTenantId(), ws.getId())).thenReturn(List.of());
        when(prepRepository.listLearningItems(principal.getTenantId(), ws.getId())).thenReturn(new ArrayList<>());
        when(mockRepository.listByWorkspace(principal.getTenantId(), ws.getId())).thenReturn(List.of());
        when(mockRepository.listAnswersForSessions(any(), any())).thenReturn(List.of());
        when(prepRepository.saveWeaknesses(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveLearningItems(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveLearningProgress(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveReadinessSnapshot(any())).thenAnswer(inv -> inv.getArgument(0));
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", 8, List.of("java")));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(
                        jobId, "SWE", "Acme", "Remote", "Java", "SENIOR", List.of("java"))));
        when(interviewAIPort.assistLearningPlan(any()))
                .thenReturn(Optional.of(new LearningPlanAssistResult(
                        "Focus on concurrency and safety.",
                        List.of("thread safety", "Technical depth"),
                        List.of("Write 2 concurrency answers with locks"),
                        "Readiness reflects limited practice depth.",
                        ConfidenceLevel.MEDIUM,
                        "stub",
                        "interview.intelligence.learning_plan",
                        "1.0.0",
                        "r1",
                        20)));
        when(auditRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var plan = service.generatePlan(principal, ws.getId());
        assertTrue(plan.totalItems() >= 1);
        assertTrue(plan.estimatedTotalMinutes() > 0);
        assertTrue(plan.roadmapSummary() != null && !plan.roadmapSummary().isBlank());

        var gaps = service.skillGaps(principal, ws.getId());
        assertTrue(gaps.gapCount() >= 1);

        var readiness = service.readinessScore(principal, ws.getId());
        assertTrue(readiness.overallScore() >= 0 && readiness.overallScore() <= 100);
        assertTrue(readiness.breakdown().containsKey("technicalKnowledge"));
        assertEquals(LearningIntelligenceApplicationService.FORMULA_VERSION, readiness.formulaVersion());
    }

    @Test
    void updateLearningItemMarksDone() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), profileId, jobId, null);
        LearningPlanItem item = new LearningPlanItem(
                UUID.randomUUID(), principal.getTenantId(), ws.getId(), "STAR practice", 1, 30);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.findLearningItem(principal.getTenantId(), item.getId())).thenReturn(Optional.of(item));
        when(prepRepository.saveLearningItem(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveLearningProgress(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.listQuestions(any(), any())).thenReturn(List.of());
        when(prepRepository.listModelAnswersForQuestions(any(), any())).thenReturn(List.of());
        when(prepRepository.listPracticeAnswersByWorkspace(any(), any())).thenReturn(List.of());
        when(prepRepository.listLearningItems(any(), any())).thenReturn(List.of(item));
        when(mockRepository.listByWorkspace(any(), any())).thenReturn(List.of());
        when(mockRepository.listAnswersForSessions(any(), any())).thenReturn(List.of());
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveReadinessSnapshot(any())).thenAnswer(inv -> inv.getArgument(0));

        var dto = service.updateItem(
                principal, ws.getId(), item.getId(), new UpdateLearningItemRequest("DONE"));
        assertEquals(LearningItemStatus.DONE.name(), dto.status());
    }

    @Test
    void refreshPlanWithoutAiIsDeterministicAndPublishesEvents() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), profileId, jobId, null);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.listQuestions(principal.getTenantId(), ws.getId())).thenReturn(List.of());
        when(prepRepository.listPracticeAnswersByWorkspace(principal.getTenantId(), ws.getId()))
                .thenReturn(List.of());
        when(prepRepository.listModelAnswersForQuestions(any(), any())).thenReturn(List.of());
        when(prepRepository.listWeaknesses(principal.getTenantId(), ws.getId())).thenReturn(List.of());
        when(prepRepository.listLearningItems(principal.getTenantId(), ws.getId())).thenReturn(new ArrayList<>());
        when(mockRepository.listByWorkspace(principal.getTenantId(), ws.getId())).thenReturn(List.of());
        when(mockRepository.listAnswersForSessions(any(), any())).thenReturn(List.of());
        when(prepRepository.saveWeaknesses(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveLearningItems(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveLearningProgress(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveReadinessSnapshot(any())).thenAnswer(inv -> inv.getArgument(0));

        var plan = service.refreshPlan(principal, ws.getId(), false);

        assertTrue(plan.totalItems() >= 0);
        verify(interviewAIPort, never()).assistLearningPlan(any());
        verify(domainEventPublisher, org.mockito.Mockito.atLeastOnce()).publish(any());
        verify(domainEventPublisher).publishAll(any());
    }

    @Test
    void readinessScoreWithoutAiSkipsAssist() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), profileId, jobId, null);
        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.listQuestions(any(), any())).thenReturn(List.of());
        when(prepRepository.listModelAnswersForQuestions(any(), any())).thenReturn(List.of());
        when(prepRepository.listPracticeAnswersByWorkspace(any(), any())).thenReturn(List.of());
        when(prepRepository.listLearningItems(any(), any())).thenReturn(List.of());
        when(mockRepository.listByWorkspace(any(), any())).thenReturn(List.of());
        when(mockRepository.listAnswersForSessions(any(), any())).thenReturn(List.of());
        when(prepRepository.saveWorkspace(any())).thenAnswer(inv -> inv.getArgument(0));
        when(prepRepository.saveReadinessSnapshot(any())).thenAnswer(inv -> inv.getArgument(0));

        var readiness = service.readinessScore(principal, ws.getId(), false);

        assertTrue(readiness.overallScore() >= 0 && readiness.overallScore() <= 100);
        verify(interviewAIPort, never()).assistLearningPlan(any());
        verify(domainEventPublisher).publishAll(any());
    }
}
