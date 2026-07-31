package com.aijobhunter.interviewintelligence.application.service;

import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.interviewintelligence.domain.event.LearningPlanUpdated;
import com.aijobhunter.interviewintelligence.domain.event.WeaknessMapUpdated;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.LearningPlanItemDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.LearningPlanResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.LearningProgressEventDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.LearningProgressResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ReadinessScoreResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.RecommendationHistoryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SkillGapDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SkillGapsResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.UpdateLearningItemRequest;
import com.aijobhunter.interviewintelligence.application.mapper.InterviewIntelligenceMapper;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.LearningPlanAssistCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.LearningPlanAssistResult;
import com.aijobhunter.interviewintelligence.application.port.InterviewIntelligenceMetrics;
import com.aijobhunter.interviewintelligence.application.port.JobQueryPort;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.interviewintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.interviewintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.interviewintelligence.domain.model.InterviewAiAuditEntry;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.LearningItemStatus;
import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import com.aijobhunter.interviewintelligence.domain.model.LearningProgressEvent;
import com.aijobhunter.interviewintelligence.domain.model.MockAnswer;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import com.aijobhunter.interviewintelligence.domain.model.ModelAnswer;
import com.aijobhunter.interviewintelligence.domain.model.PracticeAnswer;
import com.aijobhunter.interviewintelligence.domain.model.ReadinessSnapshot;
import com.aijobhunter.interviewintelligence.domain.model.WeaknessItem;
import com.aijobhunter.interviewintelligence.domain.model.WeaknessSeverity;
import com.aijobhunter.interviewintelligence.domain.port.InterviewAiAuditRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.InterviewPrepRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.MockInterviewRepositoryPort;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Learning Intelligence: skill gaps, learning plans, readiness (deterministic), progress.
 * Reuses practice critiques, mock sessions, questions, model answers — no new interview engine.
 */
@Service
public class LearningIntelligenceApplicationService {

    public static final String FORMULA_VERSION = "learning-readiness-1.0.0";

    private final InterviewPrepRepositoryPort prepRepository;
    private final MockInterviewRepositoryPort mockRepository;
    private final InterviewAiAuditRepositoryPort auditRepository;
    private final ProfileQueryPort profileQueryPort;
    private final JobQueryPort jobQueryPort;
    private final InterviewAIPort interviewAIPort;
    private final InterviewIntelligenceMapper mapper;
    private final ObjectMapper objectMapper;
    private final InterviewIntelligenceMetrics metrics;
    private final DomainEventPublisher domainEventPublisher;

    public LearningIntelligenceApplicationService(
            InterviewPrepRepositoryPort prepRepository,
            MockInterviewRepositoryPort mockRepository,
            InterviewAiAuditRepositoryPort auditRepository,
            ProfileQueryPort profileQueryPort,
            JobQueryPort jobQueryPort,
            InterviewAIPort interviewAIPort,
            InterviewIntelligenceMapper mapper,
            ObjectMapper objectMapper,
            InterviewIntelligenceMetrics metrics,
            DomainEventPublisher domainEventPublisher) {
        this.prepRepository = prepRepository;
        this.mockRepository = mockRepository;
        this.auditRepository = auditRepository;
        this.profileQueryPort = profileQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.interviewAIPort = interviewAIPort;
        this.mapper = mapper;
        this.objectMapper = objectMapper.findAndRegisterModules();
        this.metrics = metrics;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Transactional
    public LearningPlanResponse generatePlan(UserPrincipal principal, UUID prepId) {
        return generateOrRefreshPlan(principal, prepId, false, true);
    }

    @Transactional
    public LearningPlanResponse refreshPlan(UserPrincipal principal, UUID prepId) {
        return refreshPlan(principal, prepId, true);
    }

    /**
     * @param allowAi when false (scheduled jobs), skip AI roadmap assist — deterministic only.
     */
    @Transactional
    public LearningPlanResponse refreshPlan(UserPrincipal principal, UUID prepId, boolean allowAi) {
        return generateOrRefreshPlan(principal, prepId, true, allowAi);
    }

    @Transactional(readOnly = true)
    public LearningPlanResponse getPlan(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<LearningPlanItem> items =
                prepRepository.listLearningItems(principal.getTenantId(), workspace.getId());
        int version = items.stream().mapToInt(LearningPlanItem::getPlanVersion).max().orElse(1);
        return toPlanResponse(workspace.getId(), items, version, null, Instant.now());
    }

    @Transactional
    public LearningPlanItemDto updateItem(
            UserPrincipal principal, UUID prepId, UUID itemId, UpdateLearningItemRequest request) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        LearningPlanItem item = prepRepository
                .findLearningItem(principal.getTenantId(), itemId)
                .orElseThrow(() -> ApiException.notFound("Learning item not found: " + itemId));
        if (!workspace.getId().equals(item.getWorkspaceId())) {
            throw ApiException.notFound("Learning item not found in workspace: " + itemId);
        }
        String status = request == null || request.status() == null
                ? "DONE"
                : request.status().trim().toUpperCase(Locale.ROOT);
        String eventType;
        switch (status) {
            case "DONE" -> {
                item.markDone();
                eventType = "ITEM_DONE";
            }
            case "SKIPPED" -> {
                item.markSkipped();
                eventType = "ITEM_SKIPPED";
            }
            case "TODO" -> {
                item.reopen();
                eventType = "ITEM_REOPENED";
            }
            default -> throw ApiException.badRequest("status must be TODO, DONE, or SKIPPED");
        }
        item = prepRepository.saveLearningItem(item);
        prepRepository.saveLearningProgress(new LearningProgressEvent(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                item.getId(),
                eventType,
                mapper.toJson(Map.of("status", item.getStatus().name(), "topic", item.getTopic()))));
        // Refresh readiness after progress change
        computeAndStoreReadiness(principal, workspace, false);
        return toItemDto(item);
    }

    @Transactional(readOnly = true)
    public SkillGapsResponse skillGaps(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<SkillGapDto> gaps = analyzeSkillGaps(principal, workspace).stream()
                .map(g -> new SkillGapDto(g.topic(), g.severity().name(), g.frequency(), g.sources(), g.evidence()))
                .toList();
        return new SkillGapsResponse(workspace.getId(), gaps.size(), gaps, Instant.now());
    }

    @Transactional
    public ReadinessScoreResponse readinessScore(UserPrincipal principal, UUID prepId) {
        return readinessScore(principal, prepId, true);
    }

    /**
     * @param withAiExplanation when false (scheduled jobs), store deterministic score only.
     */
    @Transactional
    public ReadinessScoreResponse readinessScore(
            UserPrincipal principal, UUID prepId, boolean withAiExplanation) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        return computeAndStoreReadiness(principal, workspace, withAiExplanation);
    }

    @Transactional(readOnly = true)
    public LearningProgressResponse progress(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<InterviewQuestion> questions =
                prepRepository.listQuestions(principal.getTenantId(), workspace.getId());
        List<UUID> qids = questions.stream().map(InterviewQuestion::getId).toList();
        int modelCount = prepRepository.listModelAnswersForQuestions(principal.getTenantId(), qids).size();
        List<PracticeAnswer> practices =
                prepRepository.listPracticeAnswersByWorkspace(principal.getTenantId(), workspace.getId());
        List<MockInterviewSession> mocks =
                mockRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        long mocksDone = mocks.stream().filter(m -> m.getStatus() == MockSessionStatus.COMPLETED).count();
        List<LearningPlanItem> learning =
                prepRepository.listLearningItems(principal.getTenantId(), workspace.getId());
        long learningDone =
                learning.stream().filter(i -> i.getStatus() == LearningItemStatus.DONE).count();
        double learningPct = learning.isEmpty() ? 0 : 100.0 * learningDone / learning.size();
        Instant lastPractice = practices.stream()
                .map(PracticeAnswer::getCreatedAt)
                .filter(t -> t != null)
                .max(Instant::compareTo)
                .orElse(null);
        String next = learning.stream()
                .filter(i -> i.getStatus() == LearningItemStatus.TODO)
                .sorted(Comparator.comparingInt(LearningPlanItem::getPriority))
                .map(i -> i.getRecommendation() != null ? i.getRecommendation() : i.getTopic())
                .findFirst()
                .orElse("Generate a learning plan to get recommendations");
        List<LearningProgressEventDto> events = prepRepository
                .listLearningProgress(principal.getTenantId(), workspace.getId())
                .stream()
                .limit(20)
                .map(e -> new LearningProgressEventDto(
                        e.getId(), e.getEventType(), e.getLearningItemId(), e.getDetailJson(), e.getCreatedAt()))
                .toList();
        long prepared = questions.stream().filter(InterviewQuestion::isPreparedFlag).count();
        return new LearningProgressResponse(
                workspace.getId(),
                workspace.getReadinessScore(),
                questions.size(),
                (int) prepared,
                modelCount,
                practices.size(),
                (int) mocksDone,
                learning.size(),
                (int) learningDone,
                Math.round(learningPct * 10.0) / 10.0,
                next,
                lastPractice,
                events);
    }

    @Transactional(readOnly = true)
    public RecommendationHistoryResponse recommendationHistory(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<LearningPlanItemDto> items = prepRepository
                .listLearningItems(principal.getTenantId(), workspace.getId())
                .stream()
                .sorted(Comparator.comparing(LearningPlanItem::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toItemDto)
                .toList();
        return new RecommendationHistoryResponse(workspace.getId(), items);
    }

    private LearningPlanResponse generateOrRefreshPlan(
            UserPrincipal principal, UUID prepId, boolean refresh, boolean allowAi) {
        Instant started = Instant.now();
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<GapSignal> gaps = analyzeSkillGaps(principal, workspace);
        persistWeaknesses(principal, workspace, gaps);

        List<LearningPlanItem> existing =
                prepRepository.listLearningItems(principal.getTenantId(), workspace.getId());
        int nextVersion = existing.stream().mapToInt(LearningPlanItem::getPlanVersion).max().orElse(0) + 1;
        if (refresh || !existing.isEmpty()) {
            for (LearningPlanItem old : existing) {
                if (old.getStatus() == LearningItemStatus.TODO) {
                    old.softDelete();
                }
            }
            prepRepository.saveLearningItems(existing);
        }

        ReadinessComputation readiness = computeReadiness(principal, workspace);
        LearningPlanAssistResult assist = null;
        if (allowAi) {
            try {
                ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
                JobSnapshot job = jobQueryPort
                        .findJob(principal.getTenantId(), workspace.getJobId())
                        .orElse(null);
                String gapsSummary = gaps.stream()
                        .map(g -> g.topic() + " (" + g.severity() + " x" + g.frequency() + ")")
                        .collect(Collectors.joining("; "));
                Optional<LearningPlanAssistResult> ai =
                        interviewAIPort.assistLearningPlan(new LearningPlanAssistCommand(
                                gapsSummary,
                                mapper.toJson(readiness.breakdown()),
                                profile.displayName() + " | " + profile.headline(),
                                job == null ? "" : job.title() + " @ " + job.company(),
                                profile.skillNames() == null ? "" : String.join(", ", profile.skillNames())));
                if (ai.isPresent()) {
                    assist = ai.get();
                    auditRepository.save(new InterviewAiAuditEntry(
                            UUID.randomUUID(),
                            principal.getTenantId(),
                            workspace.getId(),
                            null,
                            "interview.learning_plan",
                            assist.providerId(),
                            assist.promptName(),
                            assist.promptVersion(),
                            assist.requestId(),
                            assist.tokensUsed(),
                            "prepId=" + prepId));
                }
            } catch (RuntimeException ignored) {
                // deterministic plan still returned
            }
        }

        List<LearningPlanItem> items = buildPlanItems(principal, workspace, gaps, assist, nextVersion);
        items = prepRepository.saveLearningItems(items);

        prepRepository.saveLearningProgress(new LearningProgressEvent(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                null,
                refresh ? "PLAN_REFRESHED" : "PLAN_GENERATED",
                mapper.toJson(Map.of("version", nextVersion, "itemCount", items.size()))));

        domainEventPublisher.publish(new LearningPlanUpdated(
                workspace.getId(), principal.getTenantId(), items.size()));
        domainEventPublisher.publish(new WeaknessMapUpdated(
                workspace.getId(), principal.getTenantId(), gaps.size()));

        // Scheduled path uses allowAi=false for plan; readiness always deterministic here
        computeAndStoreReadiness(principal, workspace, false);

        String roadmap = assist == null || assist.roadmapSummary() == null
                ? defaultRoadmap(gaps, readiness.overall())
                : assist.roadmapSummary();
        metrics.recordLearningPlan(true, Duration.between(started, Instant.now()), items.size());
        return toPlanResponse(workspace.getId(), items, nextVersion, roadmap, Instant.now());
    }

    private List<LearningPlanItem> buildPlanItems(
            UserPrincipal principal,
            InterviewPrepWorkspace workspace,
            List<GapSignal> gaps,
            LearningPlanAssistResult assist,
            int version) {
        List<String> priorityHints = assist == null ? List.of() : assist.priorityOrderHints();
        List<String> practiceHints = assist == null ? List.of() : assist.practiceRecommendations();
        Map<String, Integer> hintRank = new HashMap<>();
        for (int i = 0; i < priorityHints.size(); i++) {
            hintRank.put(normalize(priorityHints.get(i)), i);
        }

        List<GapSignal> ordered = new ArrayList<>(gaps);
        ordered.sort(Comparator
                .comparingInt((GapSignal g) -> hintRank.getOrDefault(normalize(g.topic()), 100))
                .thenComparing(GapSignal::severity)
                .thenComparing(Comparator.comparingInt(GapSignal::frequency).reversed()));

        if (ordered.isEmpty()) {
            LearningPlanItem baseline = new LearningPlanItem(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    "Core interview storytelling (STAR)",
                    1,
                    45);
            baseline.setPlanVersion(version);
            baseline.setRecommendation("Practice 3 behavioral answers using STAR with metrics.");
            baseline.setRationale("No strong skill gaps detected yet; build foundational interview narrative.");
            return List.of(baseline);
        }

        List<LearningPlanItem> items = new ArrayList<>();
        int priority = 1;
        for (GapSignal gap : ordered) {
            if (priority > 12) {
                break;
            }
            int minutes = switch (gap.severity()) {
                case HIGH -> 90;
                case MEDIUM -> 60;
                case LOW -> 30;
            };
            LearningPlanItem item = new LearningPlanItem(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    gap.topic(),
                    priority,
                    minutes);
            item.setPlanVersion(version);
            String practice = priority - 1 < practiceHints.size()
                    ? practiceHints.get(priority - 1)
                    : "Rehearse 2 timed answers on \"" + gap.topic() + "\" and review model answers.";
            item.setRecommendation(practice);
            item.setRationale("Detected from " + String.join(", ", gap.sources()) + " (freq=" + gap.frequency() + ")");
            item.setSourceGapJson(mapper.toJson(Map.of(
                    "topic", gap.topic(),
                    "severity", gap.severity().name(),
                    "frequency", gap.frequency(),
                    "evidence", gap.evidence())));
            if (!gap.relatedQuestionIds().isEmpty()) {
                item.setRelatedQuestionIdsJson(mapper.toJson(gap.relatedQuestionIds()));
            }
            items.add(item);
            priority++;
        }
        return items;
    }

    private void persistWeaknesses(
            UserPrincipal principal, InterviewPrepWorkspace workspace, List<GapSignal> gaps) {
        // Replace prior SYSTEM gaps for this analysis cycle
        List<WeaknessItem> existing =
                prepRepository.listWeaknesses(principal.getTenantId(), workspace.getId());
        for (WeaknessItem w : existing) {
            if ("LEARNING_ENGINE".equals(w.getSource())) {
                w.softDelete();
            }
        }
        if (!existing.isEmpty()) {
            prepRepository.saveWeaknesses(existing);
        }
        List<WeaknessItem> fresh = new ArrayList<>();
        for (GapSignal g : gaps) {
            WeaknessItem w = new WeaknessItem(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    g.topic(),
                    g.severity(),
                    "LEARNING_ENGINE");
            w.setEvidenceJson(mapper.toJson(Map.of(
                    "frequency", g.frequency(),
                    "sources", g.sources(),
                    "evidence", g.evidence())));
            fresh.add(w);
        }
        prepRepository.saveWeaknesses(fresh);
    }

    private List<GapSignal> analyzeSkillGaps(UserPrincipal principal, InterviewPrepWorkspace workspace) {
        Map<String, GapAccumulator> map = new LinkedHashMap<>();
        UUID tenant = principal.getTenantId();
        UUID ws = workspace.getId();

        List<PracticeAnswer> practices = prepRepository.listPracticeAnswersByWorkspace(tenant, ws);
        for (PracticeAnswer p : practices) {
            if (p.getTotalScore() != null && p.getTotalScore() < 70) {
                accumulate(map, "Low practice scores", WeaknessSeverity.MEDIUM, "PRACTICE", "score=" + p.getTotalScore(), p.getQuestionId());
            }
            for (String m : mapper.readStringList(p.getMissingConceptsJson())) {
                accumulate(map, m, WeaknessSeverity.HIGH, "PRACTICE_MISSING", m, p.getQuestionId());
            }
            for (String w : mapper.readStringList(p.getWeaknessesJson())) {
                accumulate(map, w, WeaknessSeverity.MEDIUM, "PRACTICE_WEAKNESS", w, p.getQuestionId());
            }
            if (p.getTechnicalScore() != null && p.getTechnicalScore() < 65) {
                accumulate(map, "Technical depth", WeaknessSeverity.HIGH, "PRACTICE_TECH", "technical=" + p.getTechnicalScore(), p.getQuestionId());
            }
            if (p.getCommunicationScore() != null && p.getCommunicationScore() < 65) {
                accumulate(map, "Communication clarity", WeaknessSeverity.MEDIUM, "PRACTICE_COMM", "communication=" + p.getCommunicationScore(), p.getQuestionId());
            }
        }

        List<MockInterviewSession> mocks = mockRepository.listByWorkspace(tenant, ws);
        List<UUID> mockIds = mocks.stream().map(MockInterviewSession::getId).toList();
        Map<UUID, List<MockAnswer>> answersBySession = mockRepository.listAnswersForSessions(tenant, mockIds).stream()
                .collect(Collectors.groupingBy(MockAnswer::getSessionId));
        for (MockInterviewSession session : mocks) {
            if (session.getStatus() != MockSessionStatus.COMPLETED) {
                continue;
            }
            List<MockAnswer> answers = answersBySession.getOrDefault(session.getId(), List.of());
            for (MockAnswer a : answers) {
                if (a.getScore() != null && a.getScore() < 70) {
                    String topic = a.getCategory() == null ? "Mock performance" : a.getCategory();
                    accumulate(map, topic, WeaknessSeverity.HIGH, "MOCK", "score=" + a.getScore(), null);
                }
                Map<String, Object> feedback = readMap(a.getFeedbackJson());
                addListGaps(map, feedback.get("weaknesses"), WeaknessSeverity.MEDIUM, "MOCK_WEAKNESS");
                addListGaps(map, feedback.get("missingConcepts"), WeaknessSeverity.HIGH, "MOCK_MISSING");
            }
            if (session.getOverallScore() != null && session.getOverallScore() < 65) {
                accumulate(map, "Overall mock readiness", WeaknessSeverity.HIGH, "MOCK_SESSION", "overall=" + session.getOverallScore(), null);
            }
        }

        for (WeaknessItem w : prepRepository.listWeaknesses(tenant, ws)) {
            if (!"LEARNING_ENGINE".equals(w.getSource())) {
                accumulate(map, w.getTopic(), w.getSeverity(), w.getSource(), "persisted", null);
            }
        }

        List<InterviewQuestion> questions = prepRepository.listQuestions(tenant, ws);
        List<UUID> qids = questions.stream().map(InterviewQuestion::getId).toList();
        int modelCount = prepRepository.listModelAnswersForQuestions(tenant, qids).size();
        if (!questions.isEmpty() && modelCount * 1.0 / questions.size() < 0.3) {
            accumulate(map, "Model answer coverage", WeaknessSeverity.LOW, "COVERAGE", "modelAnswers=" + modelCount + "/" + questions.size(), null);
        }
        long prepared = questions.stream().filter(InterviewQuestion::isPreparedFlag).count();
        if (!questions.isEmpty() && prepared * 1.0 / questions.size() < 0.2) {
            accumulate(map, "Question preparation", WeaknessSeverity.MEDIUM, "COVERAGE", "prepared=" + prepared + "/" + questions.size(), null);
        }

        return map.values().stream()
                .map(GapAccumulator::toSignal)
                .sorted(Comparator.comparing(GapSignal::severity).thenComparing(Comparator.comparingInt(GapSignal::frequency).reversed()))
                .toList();
    }

    @SuppressWarnings("unchecked")
    private void addListGaps(
            Map<String, GapAccumulator> map, Object raw, WeaknessSeverity severity, String source) {
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                if (o != null) {
                    accumulate(map, o.toString(), severity, source, o.toString(), null);
                }
            }
        }
    }

    private void accumulate(
            Map<String, GapAccumulator> map,
            String topic,
            WeaknessSeverity severity,
            String source,
            String evidence,
            UUID questionId) {
        if (topic == null || topic.isBlank()) {
            return;
        }
        String key = normalize(topic);
        GapAccumulator acc = map.computeIfAbsent(key, k -> new GapAccumulator(topic.trim()));
        acc.add(severity, source, evidence, questionId);
    }

    private ReadinessScoreResponse computeAndStoreReadiness(
            UserPrincipal principal, InterviewPrepWorkspace workspace, boolean withAiExplanation) {
        Instant started = Instant.now();
        ReadinessComputation computation = computeReadiness(principal, workspace);
        String breakdownJson = mapper.toJson(computation.breakdown());
        workspace.updateReadiness(computation.overall(), breakdownJson);
        prepRepository.saveWorkspace(workspace);
        domainEventPublisher.publishAll(workspace.pullDomainEvents());

        ReadinessSnapshot snapshot = new ReadinessSnapshot(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                computation.overall(),
                breakdownJson);
        String explanation = null;
        if (withAiExplanation) {
            try {
                ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
                JobSnapshot job = jobQueryPort
                        .findJob(principal.getTenantId(), workspace.getJobId())
                        .orElse(null);
                Optional<LearningPlanAssistResult> ai = interviewAIPort.assistLearningPlan(new LearningPlanAssistCommand(
                        "n/a",
                        breakdownJson,
                        profile.displayName() + " | " + profile.headline(),
                        job == null ? "" : job.title() + " @ " + job.company(),
                        profile.skillNames() == null ? "" : String.join(", ", profile.skillNames())));
                if (ai.isPresent()) {
                    LearningPlanAssistResult r = ai.get();
                    explanation = r.readinessExplanation() != null ? r.readinessExplanation() : r.roadmapSummary();
                    InterviewAiAuditEntry audit = auditRepository.save(new InterviewAiAuditEntry(
                            UUID.randomUUID(),
                            principal.getTenantId(),
                            workspace.getId(),
                            null,
                            "interview.readiness_explain",
                            r.providerId(),
                            r.promptName(),
                            r.promptVersion(),
                            r.requestId(),
                            r.tokensUsed(),
                            "prepId=" + workspace.getId()));
                    snapshot.setAiMetadata(r.providerId(), r.promptName(), r.promptVersion(), audit.getId());
                }
            } catch (RuntimeException ignored) {
                // score remains deterministic
            }
        }
        if (explanation == null) {
            explanation = "Deterministic readiness " + computation.overall()
                    + " using formula " + FORMULA_VERSION
                    + " (technical, communication, consistency, coverage, mock, practice trend).";
        }
        snapshot.setExplanation(explanation);
        snapshot = prepRepository.saveReadinessSnapshot(snapshot);

        metrics.recordReadiness(true, Duration.between(started, Instant.now()));
        return new ReadinessScoreResponse(
                workspace.getId(),
                computation.overall(),
                computation.breakdown(),
                explanation,
                FORMULA_VERSION,
                snapshot.getGeneratedAt(),
                snapshot.getId());
    }

    private ReadinessComputation computeReadiness(UserPrincipal principal, InterviewPrepWorkspace workspace) {
        UUID tenant = principal.getTenantId();
        UUID ws = workspace.getId();
        List<InterviewQuestion> questions = prepRepository.listQuestions(tenant, ws);
        List<UUID> qids = questions.stream().map(InterviewQuestion::getId).toList();
        List<ModelAnswer> models = prepRepository.listModelAnswersForQuestions(tenant, qids);
        List<PracticeAnswer> practices = prepRepository.listPracticeAnswersByWorkspace(tenant, ws);
        List<MockInterviewSession> mocks = mockRepository.listByWorkspace(tenant, ws);
        List<LearningPlanItem> learning = prepRepository.listLearningItems(tenant, ws);

        double questionCoverage = questions.isEmpty()
                ? 0
                : 100.0 * questions.stream().filter(InterviewQuestion::isPreparedFlag).count() / questions.size();
        double modelCoverage = questions.isEmpty() ? 0 : 100.0 * models.size() / questions.size();
        double coverage = clamp(0.5 * questionCoverage + 0.5 * modelCoverage);

        List<Double> techScores = new ArrayList<>();
        List<Double> commScores = new ArrayList<>();
        List<Double> overallPractice = new ArrayList<>();
        for (PracticeAnswer p : practices) {
            if (p.getTechnicalScore() != null) {
                techScores.add(p.getTechnicalScore());
            }
            if (p.getCommunicationScore() != null) {
                commScores.add(p.getCommunicationScore());
            }
            if (p.getTotalScore() != null) {
                overallPractice.add(p.getTotalScore());
            }
        }
        List<UUID> mockSessionIds = mocks.stream().map(MockInterviewSession::getId).toList();
        Map<UUID, List<MockAnswer>> mockAnswersBySession =
                mockRepository.listAnswersForSessions(tenant, mockSessionIds).stream()
                        .collect(Collectors.groupingBy(MockAnswer::getSessionId));
        for (MockInterviewSession s : mocks) {
            if (s.getStatus() != MockSessionStatus.COMPLETED) {
                continue;
            }
            for (MockAnswer a : mockAnswersBySession.getOrDefault(s.getId(), List.of())) {
                Map<String, Object> fb = readMap(a.getFeedbackJson());
                number(fb.get("technicalAccuracy")).ifPresent(techScores::add);
                number(fb.get("communicationQuality")).ifPresent(commScores::add);
                if (a.getScore() != null) {
                    overallPractice.add(a.getScore());
                }
            }
        }
        double technical = techScores.isEmpty() ? coverage * 0.6 : avg(techScores);
        double communication = commScores.isEmpty() ? 50.0 : avg(commScores);

        double consistency = 50.0;
        if (overallPractice.size() >= 2) {
            double mean = avg(overallPractice);
            double var = 0;
            for (double v : overallPractice) {
                var += (v - mean) * (v - mean);
            }
            var /= overallPractice.size();
            double std = Math.sqrt(var);
            consistency = clamp(100.0 - std * 2.5);
        } else if (overallPractice.size() == 1) {
            consistency = 55.0;
        }

        double mockPerformance = mocks.stream()
                .filter(m -> m.getStatus() == MockSessionStatus.COMPLETED && m.getOverallScore() != null)
                .sorted(Comparator.comparing(MockInterviewSession::getCompletedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(MockInterviewSession::getOverallScore)
                .findFirst()
                .orElse(practices.isEmpty() ? 0.0 : avg(overallPractice.isEmpty() ? List.of(40.0) : overallPractice));

        double practiceTrend = 50.0;
        if (overallPractice.size() >= 2) {
            int n = overallPractice.size();
            // practices listed newest first? list is by workspace - order by created
            List<PracticeAnswer> ordered = practices.stream()
                    .filter(p -> p.getTotalScore() != null)
                    .sorted(Comparator.comparing(PracticeAnswer::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                    .toList();
            if (ordered.size() >= 2) {
                double first = ordered.get(0).getTotalScore();
                double last = ordered.get(ordered.size() - 1).getTotalScore();
                practiceTrend = clamp(50.0 + (last - first));
            }
        } else if (overallPractice.size() == 1) {
            practiceTrend = overallPractice.getFirst();
        }

        long learningDone = learning.stream().filter(i -> i.getStatus() == LearningItemStatus.DONE).count();
        double learningCompletion = learning.isEmpty() ? 0 : 100.0 * learningDone / learning.size();

        // Extended breakdown weights
        double overall = clamp(
                0.20 * technical
                        + 0.15 * communication
                        + 0.15 * consistency
                        + 0.20 * coverage
                        + 0.20 * mockPerformance
                        + 0.10 * practiceTrend);

        // Also include PRD blend components for transparency
        Map<String, Object> breakdown = new LinkedHashMap<>();
        breakdown.put("formulaVersion", FORMULA_VERSION);
        breakdown.put("technicalKnowledge", round1(technical));
        breakdown.put("communication", round1(communication));
        breakdown.put("consistency", round1(consistency));
        breakdown.put("coverage", round1(coverage));
        breakdown.put("mockPerformance", round1(mockPerformance));
        breakdown.put("practiceTrend", round1(practiceTrend));
        breakdown.put("weights", Map.of(
                "technicalKnowledge", 0.20,
                "communication", 0.15,
                "consistency", 0.15,
                "coverage", 0.20,
                "mockPerformance", 0.20,
                "practiceTrend", 0.10));
        breakdown.put("legacyBlend", Map.of(
                "questionCoverage", round1(questionCoverage),
                "modelAnswerCoverage", round1(modelCoverage),
                "mockPerformance", round1(mockPerformance),
                "learningCompletion", round1(learningCompletion),
                "legacyScore", round1(clamp(
                        0.25 * questionCoverage
                                + 0.25 * modelCoverage
                                + 0.30 * mockPerformance
                                + 0.20 * learningCompletion))));
        breakdown.put("inputs", Map.of(
                "questionCount", questions.size(),
                "practiceCount", practices.size(),
                "mockCompleted", mocks.stream().filter(m -> m.getStatus() == MockSessionStatus.COMPLETED).count(),
                "learningItems", learning.size(),
                "learningDone", learningDone));

        return new ReadinessComputation(round1(overall), breakdown);
    }

    private LearningPlanResponse toPlanResponse(
            UUID prepId, List<LearningPlanItem> items, int version, String roadmap, Instant at) {
        int done = (int) items.stream().filter(i -> i.getStatus() == LearningItemStatus.DONE).count();
        int minutes = items.stream().mapToInt(LearningPlanItem::getEstMinutes).sum();
        return new LearningPlanResponse(
                prepId,
                version,
                roadmap,
                items.size(),
                done,
                minutes,
                items.stream().map(this::toItemDto).toList(),
                at);
    }

    private LearningPlanItemDto toItemDto(LearningPlanItem item) {
        List<UUID> related = List.of();
        if (item.getRelatedQuestionIdsJson() != null) {
            try {
                related = objectMapper.readValue(item.getRelatedQuestionIdsJson(), new TypeReference<>() {});
            } catch (Exception ignored) {
                related = List.of();
            }
        }
        return new LearningPlanItemDto(
                item.getId(),
                item.getTopic(),
                item.getPriority(),
                item.getEstMinutes(),
                item.getStatus().name(),
                item.getRecommendation(),
                item.getRationale(),
                related,
                item.getPlanVersion(),
                item.getCompletedAt(),
                item.getCreatedAt(),
                item.getUpdatedAt());
    }

    private String defaultRoadmap(List<GapSignal> gaps, double readiness) {
        if (gaps.isEmpty()) {
            return "Focus on STAR storytelling and timed mock interviews. Current readiness " + readiness + ".";
        }
        return "Prioritize " + gaps.getFirst().topic()
                + " then address remaining skill gaps. Estimated readiness "
                + readiness + "/100.";
    }

    private InterviewPrepWorkspace requireAccessible(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = prepRepository
                .findWorkspace(principal.getTenantId(), prepId)
                .orElseThrow(() -> ApiException.notFound("Interview prep workspace not found: " + prepId));
        if (!isElevated(principal) && !workspace.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's interview prep");
        }
        return workspace;
    }

    private static boolean isElevated(UserPrincipal principal) {
        var roles = principal.getRoles();
        return roles.contains("ORG_OWNER")
                || roles.contains("ORG_ADMIN")
                || roles.contains("RECRUITER")
                || roles.contains("PLATFORM_ADMIN");
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    private static double avg(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    private static double clamp(double v) {
        if (v < 0) {
            return 0;
        }
        if (v > 100) {
            return 100;
        }
        return v;
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    private Map<String, Object> readMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }

    private static Optional<Double> number(Object o) {
        if (o instanceof Number n) {
            return Optional.of(n.doubleValue());
        }
        if (o instanceof String s) {
            try {
                return Optional.of(Double.parseDouble(s));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private record ReadinessComputation(double overall, Map<String, Object> breakdown) {
    }

    private record GapSignal(
            String topic,
            WeaknessSeverity severity,
            int frequency,
            List<String> sources,
            List<String> evidence,
            List<UUID> relatedQuestionIds) {
    }

    private static final class GapAccumulator {
        private final String topic;
        private WeaknessSeverity severity = WeaknessSeverity.LOW;
        private int frequency;
        private final List<String> sources = new ArrayList<>();
        private final List<String> evidence = new ArrayList<>();
        private final List<UUID> questionIds = new ArrayList<>();

        GapAccumulator(String topic) {
            this.topic = topic;
        }

        void add(WeaknessSeverity sev, String source, String ev, UUID qid) {
            frequency++;
            if (sev.ordinal() > severity.ordinal()) {
                severity = sev;
            }
            if (source != null && !sources.contains(source)) {
                sources.add(source);
            }
            if (ev != null && evidence.size() < 8) {
                evidence.add(ev);
            }
            if (qid != null && !questionIds.contains(qid)) {
                questionIds.add(qid);
            }
        }

        GapSignal toSignal() {
            return new GapSignal(topic, severity, frequency, List.copyOf(sources), List.copyOf(evidence), List.copyOf(questionIds));
        }
    }
}
