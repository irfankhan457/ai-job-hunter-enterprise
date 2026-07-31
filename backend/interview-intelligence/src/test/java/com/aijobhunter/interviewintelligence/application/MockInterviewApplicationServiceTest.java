package com.aijobhunter.interviewintelligence.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CreateMockSessionRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SubmitMockAnswerRequest;
import com.aijobhunter.interviewintelligence.application.mapper.InterviewIntelligenceMapper;
import com.aijobhunter.interviewintelligence.application.pipeline.DeterministicQuestionEngine;
import com.aijobhunter.interviewintelligence.application.pipeline.InterviewQuestionCatalog;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.PracticeCritiqueResult;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.interviewintelligence.infrastructure.metrics.InMemoryInterviewIntelligenceMetrics;
import com.aijobhunter.interviewintelligence.application.port.JobQueryPort;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.interviewintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.interviewintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.interviewintelligence.application.service.MockInterviewApplicationService;
import com.aijobhunter.interviewintelligence.domain.model.ConfidenceLevel;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.MockAnswer;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockMode;
import com.aijobhunter.interviewintelligence.domain.model.MockQuestionItem;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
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
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MockInterviewApplicationServiceTest {

    @Mock
    MockInterviewRepositoryPort mockRepository;
    @Mock
    InterviewPrepRepositoryPort prepRepository;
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

    MockInterviewApplicationService service;
    UserPrincipal principal;
    UUID profileId;
    UUID jobId;

    @BeforeEach
    void setUp() {
        InterviewQuestionCatalog catalog = new InterviewQuestionCatalog();
        service = new MockInterviewApplicationService(
                mockRepository,
                prepRepository,
                auditRepository,
                profileQueryPort,
                jobQueryPort,
                new DeterministicQuestionEngine(catalog),
                interviewAIPort,
                new InterviewIntelligenceMapper(new ObjectMapper().findAndRegisterModules()),
                new InMemoryInterviewIntelligenceMetrics(),
                domainEventPublisher);
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@ex.com", "x", true, Set.of("CANDIDATE"));
        profileId = UUID.randomUUID();
        jobId = UUID.randomUUID();
    }

    @Test
    void createStartSubmitCompletesSession() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), profileId, jobId, null);
        InterviewQuestion q1 = question(ws.getId(), 1, "Q1 ownership");
        InterviewQuestion q2 = question(ws.getId(), 2, "Q2 design");

        when(prepRepository.findWorkspace(principal.getTenantId(), ws.getId())).thenReturn(Optional.of(ws));
        when(prepRepository.listQuestions(principal.getTenantId(), ws.getId())).thenReturn(List.of(q1, q2));
        when(profileQueryPort.getProfile(eq(principal), eq(profileId)))
                .thenReturn(new ProfileSnapshot(profileId, "Ada", "Eng", "SENIOR", 8, List.of("java")));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(
                        jobId, "SWE", "Acme", "Remote", "Java", "SENIOR", List.of("java"))));

        AtomicReference<MockInterviewSession> sessionRef = new AtomicReference<>();
        List<MockQuestionItem> items = new ArrayList<>();
        List<MockAnswer> answers = new ArrayList<>();

        when(mockRepository.saveSession(any())).thenAnswer(inv -> {
            MockInterviewSession s = inv.getArgument(0);
            sessionRef.set(s);
            return s;
        });
        when(mockRepository.saveItems(any())).thenAnswer(inv -> {
            @SuppressWarnings("unchecked")
            List<MockQuestionItem> list = new ArrayList<>((List<MockQuestionItem>) inv.getArgument(0));
            items.clear();
            items.addAll(list);
            return list;
        });
        when(mockRepository.listItems(eq(principal.getTenantId()), any()))
                .thenAnswer(inv -> List.copyOf(items));
        when(mockRepository.findSession(eq(principal.getTenantId()), any()))
                .thenAnswer(inv -> Optional.ofNullable(sessionRef.get()));
        when(mockRepository.listAnswers(eq(principal.getTenantId()), any()))
                .thenAnswer(inv -> List.copyOf(answers));
        when(mockRepository.findAnswerByItem(eq(principal.getTenantId()), any())).thenReturn(Optional.empty());
        when(mockRepository.saveAnswer(any())).thenAnswer(inv -> {
            MockAnswer a = inv.getArgument(0);
            answers.add(a);
            return a;
        });
        when(prepRepository.findQuestion(eq(principal.getTenantId()), eq(q1.getId()))).thenReturn(Optional.of(q1));
        when(prepRepository.findQuestion(eq(principal.getTenantId()), eq(q2.getId()))).thenReturn(Optional.of(q2));
        when(prepRepository.findModelAnswerByQuestion(any(), any())).thenReturn(Optional.empty());
        when(prepRepository.findEnrichmentByQuestion(any(), any())).thenReturn(Optional.empty());
        when(prepRepository.savePracticeAnswer(any())).thenAnswer(inv -> inv.getArgument(0));
        when(auditRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(interviewAIPort.critiquePracticeAnswer(any()))
                .thenReturn(Optional.of(new PracticeCritiqueResult(
                        75,
                        70,
                        80,
                        75,
                        "ok",
                        List.of("clear"),
                        List.of("depth"),
                        List.of(),
                        List.of("add metrics"),
                        List.of("practice again"),
                        ConfidenceLevel.MEDIUM,
                        "stub",
                        "interview.intelligence.critique_answer",
                        "1.0.0",
                        "r1",
                        10)));

        var created = service.createSession(
                principal,
                new CreateMockSessionRequest(
                        ws.getId(), MockMode.QUICK, 2, null, null, null, 120, 1L, false));
        assertEquals(MockSessionStatus.READY, created.status());
        assertEquals(2, created.questionCount());
        assertEquals(2, items.size());

        var started = service.startSession(principal, created.id());
        assertEquals(MockSessionStatus.IN_PROGRESS, started.status());

        var after1 = service.submitAnswer(
                principal,
                created.id(),
                new SubmitMockAnswerRequest(items.get(0).getId(), "Answer one with structure", 30));
        assertEquals(1, after1.answeredCount());
        assertEquals(MockSessionStatus.IN_PROGRESS, after1.status());

        var after2 = service.submitAnswer(
                principal,
                created.id(),
                new SubmitMockAnswerRequest(items.get(1).getId(), "Answer two with tradeoffs", 45));
        assertEquals(MockSessionStatus.COMPLETED, after2.status());
        assertNotNull(after2.summary());
        assertEquals(2, after2.summary().answeredCount());
        assertEquals(75.0, after2.overallScore());
        verify(domainEventPublisher).publishAll(any());
    }

    private InterviewQuestion question(UUID workspaceId, int rank, String body) {
        return new InterviewQuestion(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspaceId,
                QuestionCategory.ROLE,
                Difficulty.MEDIUM,
                body,
                QuestionSource.DETERMINISTIC,
                ConfidenceLevel.HIGH,
                rank);
    }
}
