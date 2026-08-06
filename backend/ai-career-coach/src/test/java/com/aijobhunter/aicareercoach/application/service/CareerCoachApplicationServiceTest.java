package com.aijobhunter.aicareercoach.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CreateCareerWorkspaceRequest;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.UpdateCareerGoalRequest;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.UpdateCareerWorkspaceRequest;
import com.aijobhunter.aicareercoach.application.mapper.CareerCoachMapper;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerGoalEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapEngine;
import com.aijobhunter.aicareercoach.application.port.CareerActionItemRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerAiAuditRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerCoachWorkspaceRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerGoalRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerMilestoneRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerProgressRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerRecommendationRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerRoadmapRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CareerCoachAIPort;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewIntelligenceQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.JobQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.CareerAiAuditEntry;
import com.aijobhunter.aicareercoach.domain.model.CareerCoachWorkspace;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerHorizon;
import com.aijobhunter.aicareercoach.domain.model.CareerMilestone;
import com.aijobhunter.aicareercoach.domain.model.CareerProgress;
import com.aijobhunter.aicareercoach.domain.model.CareerRecommendation;
import com.aijobhunter.aicareercoach.domain.model.CareerRoadmap;
import com.aijobhunter.aicareercoach.domain.model.CoachWorkspaceStatus;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import com.aijobhunter.aicareercoach.domain.model.MilestoneStatus;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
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
class CareerCoachApplicationServiceTest {

    @Mock
    CareerCoachWorkspaceRepositoryPort workspaceRepository;

    @Mock
    CareerGoalRepositoryPort goalRepository;

    @Mock
    CareerRoadmapRepositoryPort roadmapRepository;

    @Mock
    CareerMilestoneRepositoryPort milestoneRepository;

    @Mock
    CareerRecommendationRepositoryPort recommendationRepository;

    @Mock
    CareerActionItemRepositoryPort actionItemRepository;

    @Mock
    CareerProgressRepositoryPort progressRepository;

    @Mock
    CareerAiAuditRepositoryPort auditRepository;

    @Mock
    CareerCoachAIPort careerCoachAIPort;

    @Mock
    ProfileQueryPort profileQueryPort;

    @Mock
    CandidateIntelligenceQueryPort candidateIntelligenceQueryPort;

    @Mock
    JobQueryPort jobQueryPort;

    @Mock
    InterviewIntelligenceQueryPort interviewIntelligenceQueryPort;

    @Mock
    AnalyticsDashboardQueryPort analyticsDashboardQueryPort;

    @Mock
    DomainEventPublisher domainEventPublisher;

    CareerCoachApplicationService service;
    UserPrincipal principal;
    UUID tenantId;
    UUID userId;
    UUID profileId;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        userId = UUID.randomUUID();
        profileId = UUID.randomUUID();
        principal = new UserPrincipal(userId, tenantId, "c@example.com", "n/a", true, Set.of("MEMBER"));
        service = new CareerCoachApplicationService(
                workspaceRepository,
                goalRepository,
                roadmapRepository,
                milestoneRepository,
                recommendationRepository,
                actionItemRepository,
                progressRepository,
                auditRepository,
                new CareerCoachMapper(new ObjectMapper().findAndRegisterModules()),
                new CareerCoachingEngine(),
                new CareerRoadmapEngine(),
                new CareerGoalEngine(),
                new CareerProgressEngine(),
                careerCoachAIPort,
                profileQueryPort,
                candidateIntelligenceQueryPort,
                jobQueryPort,
                interviewIntelligenceQueryPort,
                analyticsDashboardQueryPort,
                domainEventPublisher);

        lenient().when(workspaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(goalRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(roadmapRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(milestoneRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(progressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(recommendationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(actionItemRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(auditRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(goalRepository.listByWorkspace(eq(tenantId), any())).thenReturn(List.of());
        lenient().when(roadmapRepository.listByWorkspace(eq(tenantId), any())).thenReturn(List.of());
        lenient().when(roadmapRepository.findLatestActive(eq(tenantId), any())).thenReturn(Optional.empty());
        lenient().when(milestoneRepository.listByWorkspace(eq(tenantId), any())).thenReturn(List.of());
        lenient().when(recommendationRepository.listByWorkspace(eq(tenantId), any())).thenReturn(List.of());
        lenient().when(actionItemRepository.listByWorkspace(eq(tenantId), any())).thenReturn(List.of());
        lenient().when(progressRepository.listByWorkspace(eq(tenantId), any())).thenReturn(List.of());
    }

    @Test
    void createWorkspaceLinksProfileAndGoal() {
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 5, List.of("Java"))));

        var response = service.createWorkspace(
                principal,
                new CreateCareerWorkspaceRequest(
                        "My Plan",
                        profileId,
                        CareerHorizon.ONE_YEAR,
                        List.of("Staff Engineer"),
                        null,
                        new UpdateCareerGoalRequest(
                                null, "Become Staff", "desc", "Staff", null, null, GoalStatus.OPEN, null),
                        "Roadmap v1"));

        assertEquals("My Plan", response.title());
        assertEquals(profileId, response.profileId());
        assertEquals(CoachWorkspaceStatus.ACTIVE, response.status());
        verify(goalRepository).save(any(CareerGoal.class));
        verify(roadmapRepository).save(any());
    }

    @Test
    void createFailsWhenProfileMissing() {
        UUID missing = UUID.randomUUID();
        when(profileQueryPort.findProfile(principal, missing)).thenReturn(Optional.empty());
        assertThrows(
                ApiException.class,
                () -> service.createWorkspace(
                        principal,
                        new CreateCareerWorkspaceRequest("Plan", missing, null, null, null, null, null)));
    }

    @Test
    void archiveWorkspace() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));

        service.archiveWorkspace(principal, wsId);
        assertEquals(CoachWorkspaceStatus.ARCHIVED, ws.getStatus());
        assertTrue(ws.isDeleted());
        verify(workspaceRepository).save(ws);
    }

    @Test
    void updateGoalAndProgress() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));

        CareerGoal existing = new CareerGoal(UUID.randomUUID(), tenantId, wsId, "Old");
        when(goalRepository.findById(tenantId, wsId, existing.getId())).thenReturn(Optional.of(existing));
        when(goalRepository.listByWorkspace(tenantId, wsId)).thenReturn(List.of(existing));

        var dto = service.updateCareerGoal(
                principal,
                wsId,
                new UpdateCareerGoalRequest(
                        existing.getId(), "New title", null, null, null, null, GoalStatus.ACHIEVED, null));
        assertEquals("New title", dto.title());
        assertEquals(GoalStatus.ACHIEVED, dto.status());
    }

    @Test
    void dashboardAggregatesAclSignals() {
        CareerCoachWorkspace ws = new CareerCoachWorkspace(UUID.randomUUID(), tenantId, userId, "Plan");
        ws.activate();
        ws.updateOverallProgress(40);
        when(workspaceRepository.listByOwner(tenantId, userId)).thenReturn(List.of(ws));
        when(goalRepository.listByWorkspace(tenantId, ws.getId())).thenReturn(List.of());
        when(recommendationRepository.listByWorkspace(tenantId, ws.getId())).thenReturn(List.of());
        when(actionItemRepository.listByWorkspace(tenantId, ws.getId())).thenReturn(List.of());
        when(profileQueryPort.findMyProfile(principal))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 5, List.of())));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId))
                .thenReturn(Optional.of(new CandidateIntelligenceSnapshot(
                        UUID.randomUUID(), profileId, "BACKEND", "SENIOR", 80, List.of(), List.of())));
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(70.0);
        when(jobQueryPort.countActiveJobs(tenantId)).thenReturn(12L);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal))
                .thenReturn(Optional.of(new AnalyticsDashboardSnapshot(5, 0.2, 0.1, 55.0)));

        var dash = service.dashboard(principal);
        assertEquals(1, dash.workspaceCount());
        assertEquals(1, dash.activeWorkspaceCount());
        assertEquals("Alex", dash.profileDisplayName());
        assertEquals("BACKEND", dash.candidatePrimaryRole());
        assertEquals(12, dash.activeJobsInTenant());
        assertEquals(70.0, dash.interviewReadinessAvg());
        assertEquals(55.0, dash.analyticsProductivityScore());
    }

    @Test
    void getForbiddenForOtherOwner() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace other = new CareerCoachWorkspace(wsId, tenantId, UUID.randomUUID(), "Other");
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(other));
        assertThrows(ApiException.class, () -> service.getWorkspace(principal, wsId));
    }

    @Test
    void updateWorkspaceMetadata() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));

        var res = service.updateWorkspace(
                principal,
                wsId,
                new UpdateCareerWorkspaceRequest(
                        "Renamed", null, CareerHorizon.SIX_MONTHS, List.of("Lead"), null, null, "RM", "Summary"));
        assertEquals("Renamed", res.title());
        assertEquals(CareerHorizon.SIX_MONTHS, res.horizon());
        assertNotNull(res);
    }

    @Test
    void analyzeDeterministicWhenAiUnavailable() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        ws.linkProfile(profileId);
        ws.updateTargetRolesJson("[\"Staff Engineer\"]");
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 6, List.of("Java"))));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId))
                .thenReturn(Optional.of(new CandidateIntelligenceSnapshot(
                        UUID.randomUUID(), profileId, "BACKEND", "SENIOR", 70, List.of("k8s"), List.of("Java"))));
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(0.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(careerCoachAIPort.enrichAnalysis(any()))
                .thenReturn(CareerCoachAIPort.AnalysisEnrichment.none(
                        "career.coach.analysis", "1.0.0", "ai.enrich.failed"));

        var analysis = service.analyzeWorkspace(principal, wsId);

        assertEquals("DETERMINISTIC", analysis.mode());
        assertFalse(analysis.summary().isBlank());
        assertFalse(analysis.recommendations().isEmpty());
        assertNotNull(ws.getInsightsJson());
        verify(auditRepository).save(any(CareerAiAuditEntry.class));
        verify(recommendationRepository, org.mockito.Mockito.atLeastOnce()).save(any(CareerRecommendation.class));
    }

    @Test
    void analyzeAiModeEnrichesSummaryAndPersistsAudit() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        ws.linkProfile(profileId);
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 6, List.of("Java", "Spring"))));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId)).thenReturn(Optional.empty());
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(40.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(careerCoachAIPort.enrichAnalysis(any()))
                .thenReturn(new CareerCoachAIPort.AnalysisEnrichment(
                        Optional.of("AI narrative summary"),
                        Optional.of("AI explanation body"),
                        0.8,
                        "stub",
                        "career.coach.analysis",
                        "1.0.0",
                        "req-abc",
                        42,
                        "ai.enrich provider=stub"));

        var analysis = service.analyzeWorkspace(principal, wsId);

        assertEquals("AI_ENRICHED", analysis.mode());
        assertEquals("AI narrative summary", analysis.summary());
        assertEquals("AI explanation body", analysis.aiExplanation());
        assertEquals("stub", analysis.providerId());
        assertEquals("career.coach.analysis", analysis.promptName());
        assertEquals("1.0.0", analysis.promptVersion());
        assertEquals("req-abc", analysis.requestId());
        assertEquals(42, analysis.tokensUsed());

        ArgumentCaptor<CareerAiAuditEntry> auditCap = ArgumentCaptor.forClass(CareerAiAuditEntry.class);
        verify(auditRepository).save(auditCap.capture());
        CareerAiAuditEntry audit = auditCap.getValue();
        assertEquals("career.coach.analysis", audit.getAction());
        assertEquals("stub", audit.getProviderId());
        assertEquals("career.coach.analysis", audit.getPromptName());
        assertEquals("1.0.0", audit.getPromptVersion());
        assertEquals("req-abc", audit.getRequestId());
        assertEquals(42, audit.getTokensUsed());
        assertTrue(audit.getDetail().contains("confidence="));
    }

    @Test
    void analyzeDoesNotMutateSourceProfile() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        ws.linkProfile(profileId);
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        ProfileSnapshot profile = new ProfileSnapshot(profileId, "Alex", "Eng", 6, List.of("Java"));
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.of(profile));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId)).thenReturn(Optional.empty());
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(0.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(careerCoachAIPort.enrichAnalysis(any()))
                .thenReturn(CareerCoachAIPort.AnalysisEnrichment.none("career.coach.analysis", "1.0.0", "none"));

        service.analyzeWorkspace(principal, wsId);

        assertEquals("Alex", profile.displayName());
        assertEquals(List.of("Java"), profile.skills());
        verify(profileQueryPort, never()).findMyProfile(principal);
    }

    @Test
    void getAnalysisRequiresStoredInsights() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        assertThrows(ApiException.class, () -> service.getAnalysis(principal, wsId));
    }

    @Test
    void listRecommendationsReturnsMappedItems() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        CareerRecommendation rec = new CareerRecommendation(
                UUID.randomUUID(),
                tenantId,
                wsId,
                com.aijobhunter.aicareercoach.domain.model.RecommendationCategory.SKILL,
                "Learn k8s");
        rec.applyBody("body", 0.8, CareerCoachApplicationService.REC_SOURCE, null);
        when(recommendationRepository.listByWorkspace(tenantId, wsId)).thenReturn(List.of(rec));

        var list = service.listRecommendations(principal, wsId);
        assertEquals(1, list.size());
        assertEquals("Learn k8s", list.get(0).title());
    }

    @Test
    void generateRoadmapDeterministicWhenAiUnavailable() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        ws.linkProfile(profileId);
        ws.updateHorizon(CareerHorizon.ONE_YEAR);
        ws.updateTargetRolesJson("[\"Staff Engineer\"]");
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 6, List.of("Java"))));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId))
                .thenReturn(Optional.of(new CandidateIntelligenceSnapshot(
                        UUID.randomUUID(), profileId, "BACKEND", "SENIOR", 70, List.of("k8s"), List.of())));
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(40.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(jobQueryPort.countActiveJobs(tenantId)).thenReturn(3L);
        when(careerCoachAIPort.enrichRoadmap(any()))
                .thenReturn(CareerCoachAIPort.RoadmapEnrichment.none(
                        "career.coach.roadmap", "1.0.0", "ai.roadmap.failed"));

        var plan = service.generateRoadmap(principal, wsId);

        assertEquals("DETERMINISTIC", plan.mode());
        assertEquals(4, plan.roadmaps().size());
        assertFalse(plan.roadmaps().get(0).milestones().isEmpty());
        assertFalse(plan.roadmaps().get(0).learningObjectives().isEmpty());
        verify(goalRepository, org.mockito.Mockito.atLeastOnce()).save(any(CareerGoal.class));
        verify(roadmapRepository, org.mockito.Mockito.atLeast(4)).save(any(CareerRoadmap.class));
        verify(milestoneRepository, org.mockito.Mockito.atLeast(4)).save(any(CareerMilestone.class));
        verify(auditRepository).save(any(CareerAiAuditEntry.class));
    }

    @Test
    void generateRoadmapAiModeEnrichesMotivation() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        ws.linkProfile(profileId);
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 6, List.of("Java"))));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId)).thenReturn(Optional.empty());
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(50.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(jobQueryPort.countActiveJobs(tenantId)).thenReturn(0L);
        when(careerCoachAIPort.enrichRoadmap(any()))
                .thenReturn(new CareerCoachAIPort.RoadmapEnrichment(
                        Optional.of("Keep shipping weekly wins"),
                        Optional.of("Foundations first, then depth"),
                        List.of("Enriched milestone 1"),
                        0.8,
                        "stub",
                        "career.coach.roadmap",
                        "1.0.0",
                        "rm-req-1",
                        20,
                        "ai.roadmap.enrich provider=stub"));

        var plan = service.generateRoadmap(principal, wsId);
        assertEquals("AI_ENRICHED", plan.mode());
        assertEquals("Keep shipping weekly wins", plan.motivation());
        assertEquals("Foundations first, then depth", plan.sequencingExplanation());
        assertEquals("career.coach.roadmap", plan.promptName());
        assertEquals("1.0.0", plan.promptVersion());
        assertEquals("rm-req-1", plan.requestId());
    }

    @Test
    void completeMilestoneAndUpdateGoal() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));

        CareerMilestone milestone = new CareerMilestone(
                UUID.randomUUID(), tenantId, UUID.randomUUID(), wsId, "Learn k8s", 1);
        when(milestoneRepository.findById(tenantId, milestone.getId())).thenReturn(Optional.of(milestone));
        when(milestoneRepository.listByWorkspace(tenantId, wsId)).thenReturn(List.of(milestone));

        var completed = service.completeMilestone(principal, wsId, milestone.getId());
        assertEquals(MilestoneStatus.COMPLETED, completed.status());
        assertNotNull(completed.completedAt());

        CareerGoal goal = new CareerGoal(UUID.randomUUID(), tenantId, wsId, "Old goal");
        when(goalRepository.findById(tenantId, wsId, goal.getId())).thenReturn(Optional.of(goal));
        var updated = service.updateGoal(
                principal,
                wsId,
                goal.getId(),
                new UpdateCareerGoalRequest(goal.getId(), "New goal", "desc", "Staff", null, null, GoalStatus.IN_PROGRESS, null));
        assertEquals("New goal", updated.title());
        assertEquals(GoalStatus.IN_PROGRESS, updated.status());
    }

    @Test
    void generateRoadmapDoesNotMutateProfile() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        ws.linkProfile(profileId);
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        ProfileSnapshot profile = new ProfileSnapshot(profileId, "Alex", "Eng", 6, List.of("Java"));
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.of(profile));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId)).thenReturn(Optional.empty());
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(0.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(jobQueryPort.countActiveJobs(tenantId)).thenReturn(0L);
        when(careerCoachAIPort.enrichRoadmap(any()))
                .thenReturn(CareerCoachAIPort.RoadmapEnrichment.none("career.coach.roadmap", "1.0.0", "none"));

        service.generateRoadmap(principal, wsId);
        assertEquals("Alex", profile.displayName());
        assertEquals(List.of("Java"), profile.skills());
    }

    @Test
    void refreshProgressDeterministicPersistsHistoryAndTips() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        ws.linkProfile(profileId);
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findProfile(principal, profileId))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Eng", 6, List.of("Java"))));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId)).thenReturn(Optional.empty());
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(45.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(jobQueryPort.countActiveJobs(tenantId)).thenReturn(0L);
        when(careerCoachAIPort.enrichProgress(any()))
                .thenReturn(CareerCoachAIPort.ProgressEnrichment.none(
                        "career.coach.progress", "1.0.0", "ai.progress.failed"));

        var coach = service.refreshProgress(principal, wsId);
        assertEquals("DETERMINISTIC", coach.mode());
        assertFalse(coach.tips().isEmpty());
        assertFalse(coach.narrative().isBlank());
        verify(progressRepository, org.mockito.Mockito.atLeast(5)).save(any(CareerProgress.class));
        verify(recommendationRepository, org.mockito.Mockito.atLeastOnce()).save(any(CareerRecommendation.class));
        verify(auditRepository).save(any(CareerAiAuditEntry.class));
        assertTrue(ws.getOverallProgressPct() >= 0);
    }

    @Test
    void refreshProgressAiEnrichesNarrativeWithoutChangingScoreLogic() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        when(profileQueryPort.findMyProfile(principal)).thenReturn(Optional.empty());
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(60.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(jobQueryPort.countActiveJobs(tenantId)).thenReturn(0L);
        when(careerCoachAIPort.enrichProgress(any()))
                .thenReturn(new CareerCoachAIPort.ProgressEnrichment(
                        Optional.of("AI narrative of progress"),
                        Optional.of("AI motivation"),
                        Optional.of("AI encouragement"),
                        Optional.of("AI explanation"),
                        "stub",
                        "career.coach.progress",
                        "1.0.0",
                        "prog-1",
                        22,
                        "ai.progress.enrich provider=stub"));

        var coach = service.refreshProgress(principal, wsId);
        assertEquals("AI_ENRICHED", coach.mode());
        assertEquals("AI narrative of progress", coach.narrative());
        assertEquals("AI motivation", coach.motivation());
        assertEquals("career.coach.progress", coach.promptName());
        assertEquals("1.0.0", coach.promptVersion());
        assertEquals("prog-1", coach.requestId());
    }

    @Test
    void refreshProgressDoesNotMutateProfile() {
        UUID wsId = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(wsId, tenantId, userId, "Plan");
        ws.activate();
        ws.linkProfile(profileId);
        when(workspaceRepository.findById(tenantId, wsId)).thenReturn(Optional.of(ws));
        ProfileSnapshot profile = new ProfileSnapshot(profileId, "Alex", "Eng", 6, List.of("Java"));
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.of(profile));
        when(candidateIntelligenceQueryPort.findLatestAnalysis(principal, profileId)).thenReturn(Optional.empty());
        when(interviewIntelligenceQueryPort.listMyPreps(principal)).thenReturn(List.of());
        when(interviewIntelligenceQueryPort.averageReadiness(principal)).thenReturn(50.0);
        when(analyticsDashboardQueryPort.loadProductivitySignals(principal)).thenReturn(Optional.empty());
        when(jobQueryPort.countActiveJobs(tenantId)).thenReturn(0L);
        when(careerCoachAIPort.enrichProgress(any()))
                .thenReturn(CareerCoachAIPort.ProgressEnrichment.none("career.coach.progress", "1.0.0", "none"));

        service.refreshProgress(principal, wsId);
        assertEquals("Alex", profile.displayName());
        assertEquals(List.of("Java"), profile.skills());
    }
}
