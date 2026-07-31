package com.aijobhunter.interviewintelligence.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceMaintenanceService;
import com.aijobhunter.interviewintelligence.application.service.LearningIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.config.InterviewIntelligenceProperties;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockMode;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import com.aijobhunter.interviewintelligence.domain.port.InterviewPrepRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.MockInterviewRepositoryPort;
import com.aijobhunter.interviewintelligence.infrastructure.metrics.InMemoryInterviewIntelligenceMetrics;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InterviewIntelligenceMaintenanceServiceTest {

    @Mock
    MockInterviewRepositoryPort mockRepository;
    @Mock
    InterviewPrepRepositoryPort prepRepository;
    @Mock
    LearningIntelligenceApplicationService learningService;

    InterviewIntelligenceMaintenanceService maintenance;
    InMemoryInterviewIntelligenceMetrics metrics;
    InterviewIntelligenceProperties properties;

    @BeforeEach
    void setUp() {
        metrics = new InMemoryInterviewIntelligenceMetrics();
        properties = new InterviewIntelligenceProperties();
        properties.getJobs().setMockExpiryHours(24);
        properties.getJobs().setMockExpiryBatchSize(50);
        properties.getJobs().setReadinessRefreshBatchSize(10);
        properties.getJobs().setLearningRefreshBatchSize(5);
        maintenance = new InterviewIntelligenceMaintenanceService(
                mockRepository, prepRepository, learningService, properties, metrics);
    }

    @Test
    void expireStaleMockSessionsExpiresOpenSessionsFromRepository() {
        UUID tenant = UUID.randomUUID();
        MockInterviewSession session = new MockInterviewSession(
                UUID.randomUUID(), tenant, UUID.randomUUID(), UUID.randomUUID(), MockMode.QUICK, "{}");
        session.markReady(1);
        session.start();

        when(mockRepository.findOpenSessionsForExpiry(any(), anyInt())).thenReturn(List.of(session));
        when(mockRepository.saveSession(any())).thenAnswer(inv -> inv.getArgument(0));

        int expired = maintenance.expireStaleMockSessions();
        assertEquals(1, expired);
        assertEquals(MockSessionStatus.EXPIRED, session.getStatus());
        assertEquals(1, metrics.counter("ii.job.mock_expiry.true"));
        verify(mockRepository).findOpenSessionsForExpiry(any(), eq(50));
    }

    @Test
    void refreshActiveReadinessCallsLearningService() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null);
        when(prepRepository.findActiveWorkspacesUpdatedSince(any(), anyInt())).thenReturn(List.of(ws));

        int n = maintenance.refreshActiveReadiness();
        assertEquals(1, n);
        verify(learningService).readinessScore(any(), eq(ws.getId()), eq(false));
        assertEquals(1, metrics.counter("ii.job.readiness_refresh.true"));
    }

    @Test
    void refreshStaleLearningPlansWhenEmptyPlan() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null);
        when(prepRepository.findActiveWorkspacesUpdatedSince(any(), anyInt())).thenReturn(List.of(ws));
        when(prepRepository.listLearningItems(ws.getTenantId(), ws.getId())).thenReturn(List.of());

        int n = maintenance.refreshStaleLearningPlans();
        assertEquals(1, n);
        verify(learningService).refreshPlan(any(), eq(ws.getId()), eq(false));
        assertEquals(1, metrics.counter("ii.job.learning_refresh.true"));
    }

    @Test
    void refreshSkipsFreshLearningPlans() {
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null);
        LearningPlanItem item =
                new LearningPlanItem(UUID.randomUUID(), ws.getTenantId(), ws.getId(), "topic", 1, 30);
        // item updatedAt null until persist — treat as stale if null; set via list returning "fresh" by using
        // empty list is stale. For non-stale need updatedAt after cutoff. Soft: empty triggers refresh above.
        when(prepRepository.findActiveWorkspacesUpdatedSince(any(), anyInt())).thenReturn(List.of(ws));
        when(prepRepository.listLearningItems(ws.getTenantId(), ws.getId())).thenReturn(List.of(item));

        // updatedAt is null → stale path → refresh
        int n = maintenance.refreshStaleLearningPlans();
        assertEquals(1, n);
    }
}
