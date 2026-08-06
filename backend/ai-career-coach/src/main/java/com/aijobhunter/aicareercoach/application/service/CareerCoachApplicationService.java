package com.aijobhunter.aicareercoach.application.service;

import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerActionPlanResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerAnalysisResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerCoachResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerDashboardResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerGoalDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerGoalResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerHealthResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerMilestoneResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerMomentumResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerProgressHistoryResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerProgressResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerRecommendationResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerRoadmapResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerWorkspaceResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerWorkspaceSummaryResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CreateCareerWorkspaceRequest;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.UpdateCareerGoalRequest;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.UpdateCareerWorkspaceRequest;
import com.aijobhunter.aicareercoach.application.mapper.CareerCoachMapper;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult.NextActionSeed;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult.RecommendationSeed;
import com.aijobhunter.aicareercoach.application.pipeline.CareerGoalEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerGoalSeed;
import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressSnapshot;
import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressSnapshot.CoachingTip;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapPlan;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapPlan.HorizonPlan;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapPlan.MilestoneSeed;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapPlan.RoadmapPayload;
import com.aijobhunter.aicareercoach.application.port.CareerActionItemRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerAiAuditRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerCoachWorkspaceRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerGoalRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerMilestoneRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerProgressRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerRecommendationRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerRoadmapRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CareerCoachAIPort;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewIntelligenceQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewPrepSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.JobQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.ActionItemStatus;
import com.aijobhunter.aicareercoach.domain.model.CareerActionItem;
import com.aijobhunter.aicareercoach.domain.model.CareerAiAuditEntry;
import com.aijobhunter.aicareercoach.domain.model.CareerCoachWorkspace;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerMilestone;
import com.aijobhunter.aicareercoach.domain.model.CareerProgress;
import com.aijobhunter.aicareercoach.domain.model.CareerRecommendation;
import com.aijobhunter.aicareercoach.domain.model.CareerRoadmap;
import com.aijobhunter.aicareercoach.domain.model.CoachWorkspaceStatus;
import com.aijobhunter.aicareercoach.domain.model.GoalPriority;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import com.aijobhunter.aicareercoach.domain.model.MilestoneStatus;
import com.aijobhunter.aicareercoach.domain.model.RecommendationCategory;
import com.aijobhunter.aicareercoach.domain.model.RecommendationStatus;
import com.aijobhunter.aicareercoach.domain.model.RoadmapStatus;
import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for career coach workspaces, summaries, and coaching analysis.
 * AI generation is limited to narrative enrichment via {@link CareerCoachAIPort}.
 */
@Service
public class CareerCoachApplicationService {

    public static final String REC_SOURCE = "career.coaching.engine";
    public static final String PROGRESS_REC_SOURCE = "career.progress.engine";
    public static final String GOAL_SOURCE_PREFIX = "[engine:";

    private final CareerCoachWorkspaceRepositoryPort workspaceRepository;
    private final CareerGoalRepositoryPort goalRepository;
    private final CareerRoadmapRepositoryPort roadmapRepository;
    private final CareerMilestoneRepositoryPort milestoneRepository;
    private final CareerRecommendationRepositoryPort recommendationRepository;
    private final CareerActionItemRepositoryPort actionItemRepository;
    private final CareerProgressRepositoryPort progressRepository;
    private final CareerAiAuditRepositoryPort auditRepository;
    private final CareerCoachMapper mapper;
    private final CareerCoachingEngine coachingEngine;
    private final CareerRoadmapEngine roadmapEngine;
    private final CareerGoalEngine goalEngine;
    private final CareerProgressEngine progressEngine;
    private final CareerCoachAIPort careerCoachAIPort;
    private final ProfileQueryPort profileQueryPort;
    private final CandidateIntelligenceQueryPort candidateIntelligenceQueryPort;
    private final JobQueryPort jobQueryPort;
    private final InterviewIntelligenceQueryPort interviewIntelligenceQueryPort;
    private final AnalyticsDashboardQueryPort analyticsDashboardQueryPort;
    private final DomainEventPublisher domainEventPublisher;

    public CareerCoachApplicationService(
            CareerCoachWorkspaceRepositoryPort workspaceRepository,
            CareerGoalRepositoryPort goalRepository,
            CareerRoadmapRepositoryPort roadmapRepository,
            CareerMilestoneRepositoryPort milestoneRepository,
            CareerRecommendationRepositoryPort recommendationRepository,
            CareerActionItemRepositoryPort actionItemRepository,
            CareerProgressRepositoryPort progressRepository,
            CareerAiAuditRepositoryPort auditRepository,
            CareerCoachMapper mapper,
            CareerCoachingEngine coachingEngine,
            CareerRoadmapEngine roadmapEngine,
            CareerGoalEngine goalEngine,
            CareerProgressEngine progressEngine,
            CareerCoachAIPort careerCoachAIPort,
            ProfileQueryPort profileQueryPort,
            CandidateIntelligenceQueryPort candidateIntelligenceQueryPort,
            JobQueryPort jobQueryPort,
            InterviewIntelligenceQueryPort interviewIntelligenceQueryPort,
            AnalyticsDashboardQueryPort analyticsDashboardQueryPort,
            DomainEventPublisher domainEventPublisher) {
        this.workspaceRepository = workspaceRepository;
        this.goalRepository = goalRepository;
        this.roadmapRepository = roadmapRepository;
        this.milestoneRepository = milestoneRepository;
        this.recommendationRepository = recommendationRepository;
        this.actionItemRepository = actionItemRepository;
        this.progressRepository = progressRepository;
        this.auditRepository = auditRepository;
        this.mapper = mapper;
        this.coachingEngine = coachingEngine;
        this.roadmapEngine = roadmapEngine;
        this.goalEngine = goalEngine;
        this.progressEngine = progressEngine;
        this.careerCoachAIPort = careerCoachAIPort;
        this.profileQueryPort = profileQueryPort;
        this.candidateIntelligenceQueryPort = candidateIntelligenceQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.interviewIntelligenceQueryPort = interviewIntelligenceQueryPort;
        this.analyticsDashboardQueryPort = analyticsDashboardQueryPort;
        this.domainEventPublisher = domainEventPublisher;
    }

    private void publishDomainEvents(AggregateRoot aggregate) {
        if (aggregate != null) {
            domainEventPublisher.publishAll(aggregate.pullDomainEvents());
        }
    }

    @Transactional
    public CareerWorkspaceResponse createWorkspace(UserPrincipal principal, CreateCareerWorkspaceRequest request) {
        UUID requestedProfileId = request.profileId();
        final UUID resolvedProfileId;
        if (requestedProfileId != null) {
            profileQueryPort
                    .findProfile(principal, requestedProfileId)
                    .orElseThrow(() -> ApiException.notFound("Profile not found: " + requestedProfileId));
            resolvedProfileId = requestedProfileId;
        } else {
            resolvedProfileId = profileQueryPort.findMyProfile(principal).map(ProfileSnapshot::id).orElse(null);
        }

        CareerCoachWorkspace workspace = new CareerCoachWorkspace(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), request.title());
        if (resolvedProfileId != null) {
            workspace.linkProfile(resolvedProfileId);
        }
        if (request.horizon() != null) {
            workspace.updateHorizon(request.horizon());
        }
        if (request.targetRoles() != null) {
            workspace.updateTargetRolesJson(mapper.toJsonList(request.targetRoles()));
        }
        if (request.preferencesJson() != null) {
            workspace.updatePreferencesJson(request.preferencesJson());
        }
        workspace.activate();
        workspace = workspaceRepository.save(workspace);
        publishDomainEvents(workspace);

        if (request.initialGoal() != null
                && request.initialGoal().title() != null
                && !request.initialGoal().title().isBlank()) {
            CareerGoal goal = applyGoalUpsert(principal, workspace, request.initialGoal());
            publishDomainEvents(goal);
        }

        if (request.roadmapTitle() != null && !request.roadmapTitle().isBlank()) {
            CareerRoadmap roadmap = new CareerRoadmap(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    request.roadmapTitle(),
                    1);
            roadmap = roadmapRepository.save(roadmap);
            publishDomainEvents(roadmap);
        }

        recomputeProgress(principal, workspace);
        workspace = workspaceRepository.save(workspace);
        publishDomainEvents(workspace);
        return toFullResponse(principal, workspace);
    }

    @Transactional(readOnly = true)
    public CareerWorkspaceResponse getWorkspace(UserPrincipal principal, UUID workspaceId) {
        return toFullResponse(principal, requireOwned(principal, workspaceId));
    }

    @Transactional(readOnly = true)
    public List<CareerWorkspaceSummaryResponse> listWorkspaces(UserPrincipal principal) {
        List<CareerCoachWorkspace> list =
                workspaceRepository.listByOwner(principal.getTenantId(), principal.getUserId());
        List<CareerWorkspaceSummaryResponse> out = new ArrayList<>();
        for (CareerCoachWorkspace ws : list) {
            int goalCount = goalRepository.listByWorkspace(principal.getTenantId(), ws.getId()).size();
            out.add(mapper.toSummary(ws, goalCount));
        }
        return out;
    }

    @Transactional
    public CareerWorkspaceResponse updateWorkspace(
            UserPrincipal principal, UUID workspaceId, UpdateCareerWorkspaceRequest request) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        if (request.title() != null) {
            workspace.rename(request.title());
        }
        if (request.horizon() != null) {
            workspace.updateHorizon(request.horizon());
        }
        if (request.targetRoles() != null) {
            workspace.updateTargetRolesJson(mapper.toJsonList(request.targetRoles()));
        }
        if (request.preferencesJson() != null) {
            workspace.updatePreferencesJson(request.preferencesJson());
        }
        if (request.profileId() != null) {
            profileQueryPort
                    .findProfile(principal, request.profileId())
                    .orElseThrow(() -> ApiException.notFound("Profile not found: " + request.profileId()));
            workspace.linkProfile(request.profileId());
        }
        workspace = workspaceRepository.save(workspace);
        publishDomainEvents(workspace);

        if (request.goal() != null) {
            publishDomainEvents(applyGoalUpsert(principal, workspace, request.goal()));
        }

        if (request.roadmapTitle() != null || request.roadmapSummary() != null) {
            updateRoadmapMetadata(principal, workspace, request.roadmapTitle(), request.roadmapSummary());
        }

        recomputeProgress(principal, workspace);
        workspace = workspaceRepository.save(workspace);
        publishDomainEvents(workspace);
        return toFullResponse(principal, workspace);
    }

    @Transactional
    public CareerGoalDto updateCareerGoal(
            UserPrincipal principal, UUID workspaceId, UpdateCareerGoalRequest request) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        CareerGoal goal = applyGoalUpsert(principal, workspace, request);
        publishDomainEvents(goal);
        recomputeProgress(principal, workspace);
        workspaceRepository.save(workspace);
        publishDomainEvents(workspace);
        return mapper.toGoalDto(goal);
    }

    @Transactional
    public void archiveWorkspace(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        workspace.archive();
        workspaceRepository.save(workspace);
        publishDomainEvents(workspace);
    }

    @Transactional(readOnly = true)
    public CareerProgressResponse progressSummary(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        return buildProgressResponse(principal, workspace);
    }

    @Transactional(readOnly = true)
    public CareerDashboardResponse dashboard(UserPrincipal principal) {
        List<CareerCoachWorkspace> workspaces =
                workspaceRepository.listByOwner(principal.getTenantId(), principal.getUserId());
        int active = (int) workspaces.stream()
                .filter(w -> w.getStatus() == CoachWorkspaceStatus.ACTIVE)
                .count();
        double avgProgress = workspaces.isEmpty()
                ? 0
                : workspaces.stream().mapToDouble(CareerCoachWorkspace::getOverallProgressPct).average().orElse(0);

        long openGoals = 0;
        long openRecs = 0;
        long openActions = 0;
        for (CareerCoachWorkspace ws : workspaces) {
            openGoals += goalRepository.listByWorkspace(principal.getTenantId(), ws.getId()).stream()
                    .filter(g -> g.getStatus() != GoalStatus.ACHIEVED && g.getStatus() != GoalStatus.DROPPED)
                    .count();
            openRecs += recommendationRepository.listByWorkspace(principal.getTenantId(), ws.getId()).stream()
                    .filter(r -> r.getStatus() == RecommendationStatus.OPEN
                            || r.getStatus() == RecommendationStatus.ACCEPTED)
                    .count();
            openActions += actionItemRepository.listByWorkspace(principal.getTenantId(), ws.getId()).stream()
                    .filter(a -> a.getStatus() == ActionItemStatus.TODO
                            || a.getStatus() == ActionItemStatus.IN_PROGRESS)
                    .count();
        }

        var profile = profileQueryPort.findMyProfile(principal);
        String profileName = profile.map(ProfileSnapshot::displayName).orElse(null);
        UUID profileId = profile.map(ProfileSnapshot::id).orElse(null);

        String primaryRole = null;
        if (profileId != null) {
            primaryRole = candidateIntelligenceQueryPort
                    .findLatestAnalysis(principal, profileId)
                    .map(CandidateIntelligenceSnapshot::primaryRole)
                    .orElse(null);
        }

        double readiness = interviewIntelligenceQueryPort.averageReadiness(principal);
        long jobs = jobQueryPort.countActiveJobs(principal.getTenantId());
        var analytics = analyticsDashboardQueryPort.loadProductivitySignals(principal);

        List<CareerWorkspaceSummaryResponse> recent = workspaces.stream()
                .sorted(Comparator.comparing(
                        CareerCoachWorkspace::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .map(ws -> mapper.toSummary(
                        ws, goalRepository.listByWorkspace(principal.getTenantId(), ws.getId()).size()))
                .toList();

        return new CareerDashboardResponse(
                workspaces.size(),
                active,
                round(avgProgress),
                openGoals,
                openRecs,
                openActions,
                readiness,
                analytics.map(a -> a.productivityScore()).orElse(null),
                analytics.map(a -> a.successRate()).orElse(null),
                profileName,
                primaryRole,
                jobs,
                recent);
    }

    /**
     * Run deterministic coaching analysis, optionally AI-enrich narrative, persist recommendations/actions/audit.
     * Never mutates source Profile Intelligence records.
     */
    @Transactional
    public CareerAnalysisResponse analyzeWorkspace(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);

        ProfileSnapshot profile = null;
        if (workspace.getProfileId() != null) {
            profile = profileQueryPort.findProfile(principal, workspace.getProfileId()).orElse(null);
        }
        if (profile == null) {
            profile = profileQueryPort.findMyProfile(principal).orElse(null);
        }

        CandidateIntelligenceSnapshot candidate = null;
        if (profile != null) {
            candidate = candidateIntelligenceQueryPort
                    .findLatestAnalysis(principal, profile.id())
                    .orElse(null);
        }

        List<InterviewPrepSnapshot> preps = interviewIntelligenceQueryPort.listMyPreps(principal);
        Double readiness = interviewIntelligenceQueryPort.averageReadiness(principal);
        var analytics = analyticsDashboardQueryPort.loadProductivitySignals(principal).orElse(null);
        List<CareerGoal> goals = goalRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<String> targetRoles = mapper.readStringList(workspace.getTargetRolesJson());

        CareerCoachingResult deterministic = coachingEngine.analyze(
                profile, candidate, preps, readiness, analytics, goals, targetRoles, workspace.getHorizon());

        String analysisJson = mapper.toAnalysisJson(deterministic);
        var enrichment = careerCoachAIPort.enrichAnalysis(analysisJson);

        CareerCoachingResult finalResult;
        if (enrichment.providerId() != null && !"none".equals(enrichment.providerId())) {
            finalResult = deterministic.withAiEnrichment(
                    enrichment.summary().orElse(null),
                    enrichment.explanation().orElse(null),
                    enrichment.confidence(),
                    enrichment.providerId(),
                    enrichment.promptName(),
                    enrichment.promptVersion(),
                    enrichment.requestId(),
                    enrichment.tokensUsed());
        } else {
            finalResult = deterministic.withFailedAi(
                    enrichment.providerId(),
                    enrichment.promptName(),
                    enrichment.promptVersion(),
                    enrichment.auditDetail());
        }

        workspace.updateInsightsJson(mapper.toAnalysisJson(finalResult));
        workspace = workspaceRepository.save(workspace);

        List<CareerRecommendation> savedRecs = persistRecommendations(principal, workspace, finalResult);
        savedRecs.forEach(this::publishDomainEvents);
        persistNextActions(principal, workspace, finalResult);

        auditRepository.save(new CareerAiAuditEntry(
                UUID.randomUUID(),
                workspace.getId(),
                principal.getTenantId(),
                "career.coach.analysis",
                finalResult.providerId(),
                finalResult.promptName(),
                finalResult.promptVersion(),
                finalResult.requestId(),
                finalResult.tokensUsed(),
                enrichment.auditDetail()
                        + " confidence="
                        + finalResult.confidence()
                        + " generatedAt="
                        + finalResult.generatedAt()
                        + " mode="
                        + finalResult.mode()));

        recomputeProgress(principal, workspace);
        workspaceRepository.save(workspace);
        publishDomainEvents(workspace);

        return mapper.toAnalysisResponse(workspace.getId(), finalResult, savedRecs);
    }

    @Transactional(readOnly = true)
    public CareerAnalysisResponse getAnalysis(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        CareerCoachingResult stored = mapper.readAnalysisJson(workspace.getInsightsJson());
        if (stored == null) {
            throw ApiException.notFound("No coaching analysis for workspace: " + workspaceId);
        }
        List<CareerRecommendation> recs =
                recommendationRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        return mapper.toAnalysisResponse(workspace.getId(), stored, recs);
    }

    @Transactional(readOnly = true)
    public List<CareerRecommendationResponse> listRecommendations(UserPrincipal principal, UUID workspaceId) {
        requireOwned(principal, workspaceId);
        return recommendationRepository.listByWorkspace(principal.getTenantId(), workspaceId).stream()
                .map(mapper::toRecommendationResponse)
                .toList();
    }

    /**
     * Deterministic multi-horizon roadmap + goal generation; AI enriches narratives only.
     * Never mutates source Profile Intelligence records.
     */
    @Transactional
    public CareerActionPlanResponse generateRoadmap(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        ContextSignals signals = loadSignals(principal, workspace);

        CareerRoadmapPlan plan = roadmapEngine.generate(
                signals.profile(),
                signals.candidate(),
                signals.readiness(),
                signals.analytics(),
                signals.goals(),
                signals.targetRoles(),
                workspace.getHorizon(),
                signals.activeJobs());

        var enrichment = careerCoachAIPort.enrichRoadmap(mapper.toRoadmapJson(plan));
        CareerRoadmapPlan finalPlan;
        if (enrichment.providerId() != null && !"none".equals(enrichment.providerId())) {
            finalPlan = plan.withAiEnrichment(
                    enrichment.motivation().orElse(null),
                    enrichment.sequencingExplanation().orElse(null),
                    enrichment.milestoneDescriptions(),
                    enrichment.providerId(),
                    enrichment.promptName(),
                    enrichment.promptVersion(),
                    enrichment.requestId(),
                    enrichment.tokensUsed());
        } else {
            finalPlan = plan.withFailedAi(
                    enrichment.providerId(),
                    enrichment.promptName(),
                    enrichment.promptVersion(),
                    enrichment.auditDetail());
        }

        List<CareerRoadmap> existing =
                roadmapRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        int nextVersion = existing.stream().mapToInt(CareerRoadmap::getVersionNumber).max().orElse(0) + 1;
        for (CareerRoadmap old : existing) {
            if (old.getStatus() == RoadmapStatus.ACTIVE || old.getStatus() == RoadmapStatus.GENERATED) {
                old.supersede();
                roadmapRepository.save(old);
            }
        }

        List<CareerRoadmapResponse> roadmapResponses = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (HorizonPlan horizon : finalPlan.horizons()) {
            CareerRoadmap roadmap = new CareerRoadmap(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    horizon.title(),
                    nextVersion);
            RoadmapPayload payload = RoadmapPayload.from(horizon, finalPlan);
            String payloadJson = mapper.toRoadmapPayloadJson(payload);
            roadmap.markGenerated(
                    payloadJson,
                    finalPlan.providerId(),
                    finalPlan.promptName(),
                    finalPlan.promptVersion());
            // Primary horizon (12-month or workspace-aligned) becomes ACTIVE
            if (horizon.horizon().name().equals(primaryHorizonKey(workspace))) {
                roadmap.activate();
            }
            roadmap = roadmapRepository.save(roadmap);
            publishDomainEvents(roadmap);

            List<CareerMilestone> savedMilestones = new ArrayList<>();
            for (MilestoneSeed seed : horizon.milestones()) {
                CareerMilestone milestone = new CareerMilestone(
                        UUID.randomUUID(),
                        principal.getTenantId(),
                        roadmap.getId(),
                        workspace.getId(),
                        seed.title(),
                        seed.ordinal());
                milestone.updateDetails(
                        null,
                        mapper.embedCategory(seed.description(), seed.category()),
                        today.plusDays(seed.daysFromStart()),
                        seed.estHours());
                CareerMilestone savedMs = milestoneRepository.save(milestone);
                publishDomainEvents(savedMs);
                savedMilestones.add(savedMs);
            }
            roadmapResponses.add(mapper.toRoadmapResponse(roadmap, savedMilestones));
        }

        List<CareerGoalSeed> goalSeeds = goalEngine.generate(
                signals.profile(),
                signals.candidate(),
                signals.preps(),
                signals.readiness(),
                signals.analytics(),
                signals.activeJobs(),
                signals.targetRoles(),
                signals.goals());
        List<CareerGoal> generatedGoals = new ArrayList<>();
        for (CareerGoalSeed seed : goalSeeds) {
            CareerGoal goal = new CareerGoal(
                    UUID.randomUUID(), principal.getTenantId(), workspace.getId(), seed.title());
            String criteria = mapper.successCriteriaJson(seed.successCriteria());
            String description = GOAL_SOURCE_PREFIX + seed.category() + "] " + seed.description();
            goal.update(
                    null,
                    description,
                    seed.targetRole(),
                    seed.targetDate(),
                    seed.priority(),
                    GoalStatus.OPEN,
                    criteria);
            CareerGoal savedGoal = goalRepository.save(goal);
            publishDomainEvents(savedGoal);
            generatedGoals.add(savedGoal);
        }

        auditRepository.save(new CareerAiAuditEntry(
                UUID.randomUUID(),
                workspace.getId(),
                principal.getTenantId(),
                "career.coach.roadmap",
                finalPlan.providerId(),
                finalPlan.promptName(),
                finalPlan.promptVersion(),
                finalPlan.requestId(),
                finalPlan.tokensUsed(),
                enrichment.auditDetail()
                        + " horizons="
                        + finalPlan.horizons().size()
                        + " goals="
                        + generatedGoals.size()
                        + " mode="
                        + finalPlan.mode()
                        + " generatedAt="
                        + finalPlan.generatedAt()));

        recomputeProgress(principal, workspace);
        workspaceRepository.save(workspace);

        List<CareerGoal> allGoals = goalRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        return mapper.toActionPlanResponse(workspace.getId(), roadmapResponses, allGoals, finalPlan);
    }

    @Transactional(readOnly = true)
    public CareerActionPlanResponse getRoadmap(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        List<CareerRoadmap> roadmaps =
                roadmapRepository.listByWorkspace(principal.getTenantId(), workspace.getId()).stream()
                        .filter(r -> r.getStatus() != RoadmapStatus.SUPERSEDED)
                        .sorted(Comparator.comparing(CareerRoadmap::getVersionNumber).reversed()
                                .thenComparing(CareerRoadmap::getTitle))
                        .toList();
        if (roadmaps.isEmpty()) {
            throw ApiException.notFound("No roadmap for workspace: " + workspaceId);
        }
        // latest version batch only
        int latestVersion = roadmaps.get(0).getVersionNumber();
        List<CareerRoadmap> latest = roadmaps.stream()
                .filter(r -> r.getVersionNumber() == latestVersion)
                .toList();
        List<CareerRoadmapResponse> responses = new ArrayList<>();
        String sequencing = null;
        String motivation = null;
        String mode = "DETERMINISTIC";
        for (CareerRoadmap r : latest) {
            List<CareerMilestone> ms =
                    milestoneRepository.listByRoadmap(principal.getTenantId(), r.getId());
            CareerRoadmapResponse resp = mapper.toRoadmapResponse(r, ms);
            responses.add(resp);
            var payload = mapper.readRoadmapPayload(r.getSummary());
            if (payload != null) {
                if (sequencing == null) {
                    sequencing = payload.sequencingExplanation();
                }
                if (motivation == null) {
                    motivation = payload.motivation();
                }
                if (payload.mode() != null) {
                    mode = payload.mode();
                }
            }
        }
        List<CareerGoal> goals = goalRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        CareerRoadmapPlan synthetic = new CareerRoadmapPlan(
                List.of(),
                sequencing,
                motivation,
                mode,
                latest.get(0).getAiProvider(),
                latest.get(0).getPromptName(),
                latest.get(0).getPromptVersion(),
                null,
                null,
                latest.get(0).getGeneratedAt());
        return mapper.toActionPlanResponse(workspace.getId(), responses, goals, synthetic);
    }

    @Transactional(readOnly = true)
    public List<CareerGoalResponse> listGoals(UserPrincipal principal, UUID workspaceId) {
        requireOwned(principal, workspaceId);
        return goalRepository.listByWorkspace(principal.getTenantId(), workspaceId).stream()
                .map(mapper::toGoalResponse)
                .toList();
    }

    @Transactional
    public CareerGoalResponse updateGoal(
            UserPrincipal principal, UUID workspaceId, UUID goalId, UpdateCareerGoalRequest request) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        CareerGoal goal = goalRepository
                .findById(principal.getTenantId(), workspaceId, goalId)
                .orElseThrow(() -> ApiException.notFound("Goal not found: " + goalId));
        goal.update(
                request.title(),
                request.description(),
                request.targetRole(),
                request.targetDate(),
                request.priority(),
                request.status(),
                request.successCriteriaJson());
        goal = goalRepository.save(goal);
        publishDomainEvents(goal);
        recomputeProgress(principal, workspace);
        workspaceRepository.save(workspace);
        publishDomainEvents(workspace);
        return mapper.toGoalResponse(goal);
    }

    @Transactional
    public CareerMilestoneResponse completeMilestone(UserPrincipal principal, UUID workspaceId, UUID milestoneId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        CareerMilestone milestone = milestoneRepository
                .findById(principal.getTenantId(), milestoneId)
                .orElseThrow(() -> ApiException.notFound("Milestone not found: " + milestoneId));
        if (!workspaceId.equals(milestone.getWorkspaceId())) {
            throw ApiException.notFound("Milestone not found: " + milestoneId);
        }
        milestone.complete();
        milestone = milestoneRepository.save(milestone);
        publishDomainEvents(milestone);
        recomputeProgress(principal, workspace);
        workspaceRepository.save(workspace);
        publishDomainEvents(workspace);
        return mapper.toMilestoneResponse(milestone, mapper.extractCategory(milestone.getDescription()));
    }

    /**
     * Refresh continuous progress tracking, persist history/trends, coach tips, and AI narrative.
     * Never mutates source Profile Intelligence records. AI never calculates scores.
     */
    @Transactional
    public CareerCoachResponse refreshProgress(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        ContextSignals signals = loadSignals(principal, workspace);
        List<CareerMilestone> milestones =
                milestoneRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerRoadmap> roadmaps =
                roadmapRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerProgress> history =
                progressRepository.listByWorkspace(principal.getTenantId(), workspace.getId());

        CareerProgressSnapshot deterministic = progressEngine.evaluate(
                signals.profile(),
                signals.candidate(),
                signals.preps(),
                signals.readiness(),
                signals.analytics(),
                signals.goals(),
                milestones,
                roadmaps,
                history,
                signals.targetRoles());

        var enrichment = careerCoachAIPort.enrichProgress(mapper.toProgressJson(deterministic));
        CareerProgressSnapshot finalSnap;
        if (enrichment.providerId() != null && !"none".equals(enrichment.providerId())) {
            finalSnap = deterministic.withAiNarrative(
                    enrichment.narrative().orElse(null),
                    enrichment.motivation().orElse(null),
                    enrichment.encouragement().orElse(null),
                    enrichment.explanation().orElse(null),
                    enrichment.providerId(),
                    enrichment.promptName(),
                    enrichment.promptVersion(),
                    enrichment.requestId(),
                    enrichment.tokensUsed());
        } else {
            finalSnap = deterministic.withFailedAi(
                    enrichment.providerId(),
                    enrichment.promptName(),
                    enrichment.promptVersion(),
                    enrichment.auditDetail());
        }

        Instant recordedAt = Instant.now();
        persistProgressMetrics(principal, workspace, finalSnap, recordedAt);
        List<CareerRecommendation> tips = persistProgressRecommendations(principal, workspace, finalSnap);
        tips.forEach(this::publishDomainEvents);

        auditRepository.save(new CareerAiAuditEntry(
                UUID.randomUUID(),
                workspace.getId(),
                principal.getTenantId(),
                "career.coach.progress",
                finalSnap.providerId(),
                finalSnap.promptName(),
                finalSnap.promptVersion(),
                finalSnap.requestId(),
                finalSnap.tokensUsed(),
                enrichment.auditDetail()
                        + " overall="
                        + finalSnap.overallProgress()
                        + " health="
                        + finalSnap.careerHealth()
                        + " momentum="
                        + finalSnap.momentumScore()
                        + " mode="
                        + finalSnap.mode()
                        + " generatedAt="
                        + finalSnap.generatedAt()));

        workspace.updateOverallProgress(finalSnap.overallProgress());
        workspaceRepository.save(workspace);
        publishDomainEvents(workspace);

        return mapper.toCoachResponse(workspace.getId(), finalSnap, tips);
    }

    @Transactional(readOnly = true)
    public CareerProgressHistoryResponse progressHistory(UserPrincipal principal, UUID workspaceId) {
        requireOwned(principal, workspaceId);
        List<CareerProgress> metrics =
                progressRepository.listByWorkspace(principal.getTenantId(), workspaceId);
        return mapper.toProgressHistory(workspaceId, metrics);
    }

    @Transactional(readOnly = true)
    public CareerCoachResponse getCoach(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        CareerProgressSnapshot snap = loadLatestSnapshot(principal, workspace);
        List<CareerRecommendation> recs = recommendationRepository
                .listByWorkspace(principal.getTenantId(), workspaceId)
                .stream()
                .filter(r -> PROGRESS_REC_SOURCE.equals(r.getSource()))
                .toList();
        return mapper.toCoachResponse(workspaceId, snap, recs);
    }

    @Transactional(readOnly = true)
    public CareerHealthResponse getHealth(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        return mapper.toHealthResponse(workspaceId, loadLatestSnapshot(principal, workspace));
    }

    @Transactional(readOnly = true)
    public CareerMomentumResponse getMomentum(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = requireOwned(principal, workspaceId);
        return mapper.toMomentumResponse(workspaceId, loadLatestSnapshot(principal, workspace));
    }

    private CareerProgressSnapshot loadLatestSnapshot(UserPrincipal principal, CareerCoachWorkspace workspace) {
        List<CareerProgress> metrics =
                progressRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        CareerProgress snapshotRow = metrics.stream()
                .filter(m -> CareerProgressSnapshot.Metrics.COACH_SNAPSHOT.equals(m.getMetricKey()))
                .max(Comparator.comparing(CareerProgress::getRecordedAt))
                .orElse(null);
        if (snapshotRow != null && snapshotRow.getNotes() != null) {
            CareerProgressSnapshot parsed = mapper.readProgressJson(snapshotRow.getNotes());
            if (parsed != null) {
                return parsed;
            }
        }
        // fall back to live deterministic evaluation (no AI, no new persistence)
        ContextSignals signals = loadSignals(principal, workspace);
        List<CareerMilestone> milestones =
                milestoneRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerRoadmap> roadmaps =
                roadmapRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        return progressEngine.evaluate(
                signals.profile(),
                signals.candidate(),
                signals.preps(),
                signals.readiness(),
                signals.analytics(),
                signals.goals(),
                milestones,
                roadmaps,
                metrics,
                signals.targetRoles());
    }

    private void persistProgressMetrics(
            UserPrincipal principal,
            CareerCoachWorkspace workspace,
            CareerProgressSnapshot snap,
            Instant recordedAt) {
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.OVERALL_PROGRESS, snap.overallProgress(), "%", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.CAREER_HEALTH, snap.careerHealth(), "%", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.MOMENTUM, snap.momentumScore(), "%", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.CONSISTENCY, snap.consistencyScore(), "%", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.COMPLETION_PCT, snap.completionPercentage(), "%", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.ROADMAP_COMPLETION, snap.roadmapCompletion(), "%", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.MILESTONE_COMPLETION, snap.milestoneCompletion(), "%", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.GOAL_COMPLETION, snap.goalCompletion(), "%", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.INTERVIEW_READINESS, snap.interviewReadiness(), "%", recordedAt, null);
        saveMetric(
                principal,
                workspace,
                CareerProgressSnapshot.Metrics.INTERVIEW_READINESS_DELTA,
                snap.interviewReadinessDelta(),
                "pts",
                recordedAt,
                null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.PRACTICE_SCORE_TREND, snap.practiceScoreTrend(), "pts", recordedAt, null);
        saveMetric(principal, workspace, CareerProgressSnapshot.Metrics.MOCK_INTERVIEW_TREND, snap.mockInterviewTrend(), "pts", recordedAt, null);
        saveMetric(
                principal,
                workspace,
                CareerProgressSnapshot.Metrics.APPLICATION_SUCCESS_TREND,
                snap.applicationSuccessTrend(),
                "pts",
                recordedAt,
                null);
        saveMetric(
                principal,
                workspace,
                CareerProgressSnapshot.Metrics.RECRUITER_ENGAGEMENT_TREND,
                snap.recruiterEngagementTrend(),
                "pts",
                recordedAt,
                null);
        saveMetric(
                principal,
                workspace,
                CareerProgressSnapshot.Metrics.COACH_SNAPSHOT,
                snap.overallProgress(),
                "json",
                recordedAt,
                mapper.toProgressJson(snap));
    }

    private void saveMetric(
            UserPrincipal principal,
            CareerCoachWorkspace workspace,
            String key,
            double value,
            String unit,
            Instant recordedAt,
            String notes) {
        CareerProgress progress = new CareerProgress(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                key,
                value,
                unit,
                recordedAt);
        if (notes != null) {
            progress.updateValue(value, notes);
        }
        progressRepository.save(progress);
    }

    private List<CareerRecommendation> persistProgressRecommendations(
            UserPrincipal principal, CareerCoachWorkspace workspace, CareerProgressSnapshot snap) {
        List<CareerRecommendation> existing =
                recommendationRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        for (CareerRecommendation rec : existing) {
            if (PROGRESS_REC_SOURCE.equals(rec.getSource()) && rec.getStatus() == RecommendationStatus.OPEN) {
                rec.dismiss();
                recommendationRepository.save(rec);
            }
        }
        List<CareerRecommendation> saved = new ArrayList<>();
        int limit = Math.min(10, snap.coachingTips().size());
        for (int i = 0; i < limit; i++) {
            CoachingTip tip = snap.coachingTips().get(i);
            RecommendationCategory category = mapTipCategory(tip.category());
            CareerRecommendation rec = new CareerRecommendation(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    category,
                    tip.message().length() > 300 ? tip.message().substring(0, 300) : tip.message());
            rec.applyBody(tip.message() + " [" + tip.code() + "]", 0.85, PROGRESS_REC_SOURCE, null);
            rec.setPriority(mapTipPriority(tip.severity()));
            saved.add(recommendationRepository.save(rec));
        }
        return saved;
    }

    private static RecommendationCategory mapTipCategory(String category) {
        if (category == null) {
            return RecommendationCategory.OTHER;
        }
        return switch (category.toUpperCase(Locale.ROOT)) {
            case "INTERVIEW" -> RecommendationCategory.INTERVIEW;
            case "SKILL", "ROADMAP" -> RecommendationCategory.SKILL;
            case "APPLICATION" -> RecommendationCategory.APPLICATION;
            case "NETWORKING" -> RecommendationCategory.NETWORKING;
            case "RESUME", "PORTFOLIO" -> RecommendationCategory.LEARNING;
            case "GOAL" -> RecommendationCategory.CAREER_MOVE;
            default -> RecommendationCategory.OTHER;
        };
    }

    private static GoalPriority mapTipPriority(String severity) {
        if (severity == null) {
            return GoalPriority.MEDIUM;
        }
        return switch (severity.toUpperCase(Locale.ROOT)) {
            case "HIGH", "CRITICAL" -> GoalPriority.HIGH;
            case "LOW", "INFO" -> GoalPriority.LOW;
            default -> GoalPriority.MEDIUM;
        };
    }

    private ContextSignals loadSignals(UserPrincipal principal, CareerCoachWorkspace workspace) {
        ProfileSnapshot profile = null;
        if (workspace.getProfileId() != null) {
            profile = profileQueryPort.findProfile(principal, workspace.getProfileId()).orElse(null);
        }
        if (profile == null) {
            profile = profileQueryPort.findMyProfile(principal).orElse(null);
        }
        CandidateIntelligenceSnapshot candidate = null;
        if (profile != null) {
            candidate = candidateIntelligenceQueryPort
                    .findLatestAnalysis(principal, profile.id())
                    .orElse(null);
        }
        List<InterviewPrepSnapshot> preps = interviewIntelligenceQueryPort.listMyPreps(principal);
        Double readiness = interviewIntelligenceQueryPort.averageReadiness(principal);
        var analytics = analyticsDashboardQueryPort.loadProductivitySignals(principal).orElse(null);
        long activeJobs = jobQueryPort.countActiveJobs(principal.getTenantId());
        List<CareerGoal> goals = goalRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<String> targetRoles = mapper.readStringList(workspace.getTargetRolesJson());
        return new ContextSignals(profile, candidate, preps, readiness, analytics, activeJobs, goals, targetRoles);
    }

    private static String primaryHorizonKey(CareerCoachWorkspace workspace) {
        if (workspace.getHorizon() == null) {
            return "TWELVE_MONTHS";
        }
        return switch (workspace.getHorizon()) {
            case THREE_MONTHS -> "NINETY_DAYS";
            case SIX_MONTHS -> "SIX_MONTHS";
            case ONE_YEAR, TWO_YEARS, FIVE_YEARS, OPEN -> "TWELVE_MONTHS";
        };
    }

    private record ContextSignals(
            ProfileSnapshot profile,
            CandidateIntelligenceSnapshot candidate,
            List<InterviewPrepSnapshot> preps,
            Double readiness,
            com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot analytics,
            long activeJobs,
            List<CareerGoal> goals,
            List<String> targetRoles) {
    }

    private List<CareerRecommendation> persistRecommendations(
            UserPrincipal principal, CareerCoachWorkspace workspace, CareerCoachingResult result) {
        List<CareerRecommendation> existing =
                recommendationRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        for (CareerRecommendation rec : existing) {
            if (REC_SOURCE.equals(rec.getSource()) && rec.getStatus() == RecommendationStatus.OPEN) {
                rec.dismiss();
                recommendationRepository.save(rec);
            }
        }

        List<CareerRecommendation> saved = new ArrayList<>();
        int limit = Math.min(12, result.recommendations().size());
        for (int i = 0; i < limit; i++) {
            RecommendationSeed seed = result.recommendations().get(i);
            CareerRecommendation rec = new CareerRecommendation(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    seed.category(),
                    seed.title());
            rec.applyBody(seed.body(), seed.confidence(), REC_SOURCE, null);
            rec.setPriority(seed.priority());
            saved.add(recommendationRepository.save(rec));
        }
        return saved;
    }

    private void persistNextActions(
            UserPrincipal principal, CareerCoachWorkspace workspace, CareerCoachingResult result) {
        List<CareerActionItem> existing =
                actionItemRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        int ordinalBase = existing.size();
        int limit = Math.min(8, result.nextActions().size());
        for (int i = 0; i < limit; i++) {
            NextActionSeed seed = result.nextActions().get(i);
            boolean duplicate = existing.stream()
                    .anyMatch(a -> a.getTitle() != null
                            && a.getTitle().equalsIgnoreCase(seed.title())
                            && a.getStatus() != ActionItemStatus.DONE
                            && a.getStatus() != ActionItemStatus.CANCELLED);
            if (duplicate) {
                continue;
            }
            CareerActionItem item = new CareerActionItem(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    seed.title(),
                    ordinalBase + i + 1);
            item.updateDetails(null, seed.description(), null);
            actionItemRepository.save(item);
        }
    }

    private CareerGoal applyGoalUpsert(
            UserPrincipal principal, CareerCoachWorkspace workspace, UpdateCareerGoalRequest request) {
        if (request == null) {
            throw ApiException.badRequest("goal payload is required");
        }
        CareerGoal goal;
        if (request.goalId() != null) {
            goal = goalRepository
                    .findById(principal.getTenantId(), workspace.getId(), request.goalId())
                    .orElseThrow(() -> ApiException.notFound("Goal not found: " + request.goalId()));
            goal.update(
                    request.title(),
                    request.description(),
                    request.targetRole(),
                    request.targetDate(),
                    request.priority(),
                    request.status(),
                    request.successCriteriaJson());
        } else {
            String title = request.title();
            if (title == null || title.isBlank()) {
                throw ApiException.badRequest("goal title is required when creating a goal");
            }
            goal = new CareerGoal(UUID.randomUUID(), principal.getTenantId(), workspace.getId(), title);
            goal.update(
                    null,
                    request.description(),
                    request.targetRole(),
                    request.targetDate(),
                    request.priority(),
                    request.status(),
                    request.successCriteriaJson());
        }
        return goalRepository.save(goal);
    }

    private void updateRoadmapMetadata(
            UserPrincipal principal, CareerCoachWorkspace workspace, String title, String summary) {
        CareerRoadmap roadmap = roadmapRepository
                .findLatestActive(principal.getTenantId(), workspace.getId())
                .or(() -> {
                    List<CareerRoadmap> all =
                            roadmapRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
                    return all.stream().findFirst();
                })
                .orElse(null);

        if (roadmap == null) {
            if (title == null || title.isBlank()) {
                return;
            }
            roadmap = new CareerRoadmap(
                    UUID.randomUUID(), principal.getTenantId(), workspace.getId(), title, 1);
            if (summary != null) {
                roadmap.updateMetadata(null, summary);
            }
            if (roadmap.getStatus() == RoadmapStatus.DRAFT && summary != null) {
                // keep as draft metadata only
            }
            roadmapRepository.save(roadmap);
            return;
        }
        roadmap.updateMetadata(title, summary);
        roadmapRepository.save(roadmap);
    }

    private void recomputeProgress(UserPrincipal principal, CareerCoachWorkspace workspace) {
        List<CareerGoal> goals = goalRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerMilestone> milestones =
                milestoneRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerActionItem> actions =
                actionItemRepository.listByWorkspace(principal.getTenantId(), workspace.getId());

        double goalPct = goals.isEmpty()
                ? 0
                : 100.0
                        * goals.stream().filter(g -> g.getStatus() == GoalStatus.ACHIEVED).count()
                        / goals.size();
        double milestonePct = milestones.isEmpty()
                ? 0
                : 100.0
                        * milestones.stream()
                                .filter(m -> m.getStatus() == MilestoneStatus.COMPLETED)
                                .count()
                        / milestones.size();
        double actionPct = actions.isEmpty()
                ? 0
                : 100.0
                        * actions.stream().filter(a -> a.getStatus() == ActionItemStatus.DONE).count()
                        / actions.size();

        double overall;
        if (goals.isEmpty() && milestones.isEmpty() && actions.isEmpty()) {
            overall = workspace.getOverallProgressPct();
        } else if (!goals.isEmpty() && !milestones.isEmpty()) {
            overall = (goalPct + milestonePct) / 2.0;
        } else if (!goals.isEmpty()) {
            overall = goalPct;
        } else if (!milestones.isEmpty()) {
            overall = milestonePct;
        } else {
            overall = actionPct;
        }
        workspace.updateOverallProgress(round(overall));
    }

    private CareerProgressResponse buildProgressResponse(UserPrincipal principal, CareerCoachWorkspace workspace) {
        List<CareerGoal> goals = goalRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerMilestone> milestones =
                milestoneRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerRecommendation> recs =
                recommendationRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerActionItem> actions =
                actionItemRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerProgress> metrics =
                progressRepository.listByWorkspace(principal.getTenantId(), workspace.getId());

        return new CareerProgressResponse(
                workspace.getId(),
                workspace.getOverallProgressPct(),
                goals.size(),
                (int) goals.stream()
                        .filter(g -> g.getStatus() == GoalStatus.OPEN || g.getStatus() == GoalStatus.IN_PROGRESS)
                        .count(),
                (int) goals.stream().filter(g -> g.getStatus() == GoalStatus.ACHIEVED).count(),
                milestones.size(),
                (int) milestones.stream().filter(m -> m.getStatus() == MilestoneStatus.COMPLETED).count(),
                (int) recs.stream()
                        .filter(r -> r.getStatus() == RecommendationStatus.OPEN
                                || r.getStatus() == RecommendationStatus.ACCEPTED)
                        .count(),
                (int) actions.stream()
                        .filter(a -> a.getStatus() == ActionItemStatus.TODO
                                || a.getStatus() == ActionItemStatus.IN_PROGRESS)
                        .count(),
                (int) actions.stream().filter(a -> a.getStatus() == ActionItemStatus.DONE).count(),
                metrics.stream().map(mapper::toProgressMetric).toList());
    }

    private CareerWorkspaceResponse toFullResponse(UserPrincipal principal, CareerCoachWorkspace workspace) {
        List<CareerGoal> goals = goalRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        CareerRoadmap active = roadmapRepository
                .findLatestActive(principal.getTenantId(), workspace.getId())
                .orElseGet(() -> roadmapRepository.listByWorkspace(principal.getTenantId(), workspace.getId()).stream()
                        .findFirst()
                        .orElse(null));
        List<CareerMilestone> milestones =
                milestoneRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        List<CareerRecommendation> recommendations =
                recommendationRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        return mapper.toWorkspaceResponse(workspace, goals, active, milestones, recommendations);
    }

    private CareerCoachWorkspace requireOwned(UserPrincipal principal, UUID workspaceId) {
        CareerCoachWorkspace workspace = workspaceRepository
                .findById(principal.getTenantId(), workspaceId)
                .orElseThrow(() -> ApiException.notFound("Workspace not found: " + workspaceId));
        workspace.assertBelongsTo(principal.getTenantId());
        workspace.assertOwnedBy(principal.getUserId());
        return workspace;
    }

    private static double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
