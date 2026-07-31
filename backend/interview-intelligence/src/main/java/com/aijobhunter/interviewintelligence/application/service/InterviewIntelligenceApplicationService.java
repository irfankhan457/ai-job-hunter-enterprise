package com.aijobhunter.interviewintelligence.application.service;

import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.error.ErrorCode;
import com.aijobhunter.common.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CatalogMetadataResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CreatePrepRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.EnrichQuestionsRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.EnrichmentBatchResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.GenerateModelAnswersRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.GenerateQuestionsRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.GeneratedQuestionSetResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ModelAnswerBatchResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ModelAnswerResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PracticeEvaluationResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PrepWorkspaceResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SubmitPracticeRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PrepWorkspaceSummaryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PreviewQuestionsRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PreviewQuestionSetResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ProgressSummaryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.QuestionEnrichmentResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.QuestionResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ReadinessStatusResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.UpdatePrepMetadataRequest;
import com.aijobhunter.interviewintelligence.application.mapper.InterviewIntelligenceMapper;
import com.aijobhunter.interviewintelligence.application.pipeline.DeterministicQuestionEngine;
import com.aijobhunter.interviewintelligence.application.pipeline.InterviewQuestionCatalog;
import com.aijobhunter.interviewintelligence.application.pipeline.QuestionSelectionCriteria;
import com.aijobhunter.interviewintelligence.application.pipeline.SelectedCatalogQuestion;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.ModelAnswerCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.ModelAnswerResult;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.PracticeCritiqueCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.PracticeCritiqueResult;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.QuestionEnrichmentCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.QuestionEnrichmentResult;
import com.aijobhunter.interviewintelligence.application.port.InterviewIntelligenceMetrics;
import com.aijobhunter.interviewintelligence.application.port.JobQueryPort;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.interviewintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.interviewintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.interviewintelligence.domain.model.AiStatus;
import com.aijobhunter.interviewintelligence.domain.model.ConfidenceLevel;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.ExperienceLevel;
import com.aijobhunter.interviewintelligence.domain.model.InterviewAiAuditEntry;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.LearningItemStatus;
import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import com.aijobhunter.interviewintelligence.domain.model.ModelAnswer;
import com.aijobhunter.interviewintelligence.domain.model.PracticeAnswer;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import com.aijobhunter.interviewintelligence.domain.model.QuestionEnrichment;
import com.aijobhunter.interviewintelligence.domain.model.QuestionSource;
import com.aijobhunter.interviewintelligence.domain.port.InterviewAiAuditRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.InterviewPrepRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.MockInterviewRepositoryPort;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application services for interview prep workspaces, deterministic questions,
 * AI enrichment, model answers, and practice critique.
 */
@Service
public class InterviewIntelligenceApplicationService {

    private final InterviewPrepRepositoryPort prepRepository;
    private final MockInterviewRepositoryPort mockRepository;
    private final InterviewAiAuditRepositoryPort auditRepository;
    private final ProfileQueryPort profileQueryPort;
    private final JobQueryPort jobQueryPort;
    private final InterviewIntelligenceMapper mapper;
    private final DeterministicQuestionEngine questionEngine;
    private final InterviewQuestionCatalog questionCatalog;
    private final InterviewAIPort interviewAIPort;
    private final InterviewIntelligenceMetrics metrics;
    private final DomainEventPublisher domainEventPublisher;
    private final int enrichTopK;
    private final int modelAnswerTopK;

    public InterviewIntelligenceApplicationService(
            InterviewPrepRepositoryPort prepRepository,
            MockInterviewRepositoryPort mockRepository,
            InterviewAiAuditRepositoryPort auditRepository,
            ProfileQueryPort profileQueryPort,
            JobQueryPort jobQueryPort,
            InterviewIntelligenceMapper mapper,
            DeterministicQuestionEngine questionEngine,
            InterviewQuestionCatalog questionCatalog,
            InterviewAIPort interviewAIPort,
            InterviewIntelligenceMetrics metrics,
            DomainEventPublisher domainEventPublisher,
            @Value("${app.interview-intelligence.ai.enrich-top-k:8}") int enrichTopK,
            @Value("${app.interview-intelligence.ai.model-answer-top-k:5}") int modelAnswerTopK) {
        this.prepRepository = prepRepository;
        this.mockRepository = mockRepository;
        this.auditRepository = auditRepository;
        this.profileQueryPort = profileQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.mapper = mapper;
        this.questionEngine = questionEngine;
        this.questionCatalog = questionCatalog;
        this.interviewAIPort = interviewAIPort;
        this.metrics = metrics;
        this.domainEventPublisher = domainEventPublisher;
        this.enrichTopK = Math.max(1, Math.min(50, enrichTopK));
        this.modelAnswerTopK = Math.max(1, Math.min(50, modelAnswerTopK));
    }

    private void publishDomainEvents(AggregateRoot aggregate) {
        if (aggregate != null) {
            domainEventPublisher.publishAll(aggregate.pullDomainEvents());
        }
    }

    @Transactional
    public PrepWorkspaceResponse createPrep(UserPrincipal principal, CreatePrepRequest request) {
        ProfileSnapshot profile = profileQueryPort.getProfile(principal, request.profileId());
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), request.jobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + request.jobId()));

        var existing = prepRepository.findActiveByProfileAndJob(
                principal.getTenantId(), request.profileId(), request.jobId());
        if (existing.isPresent()) {
            throw ApiException.conflict("Interview prep workspace already exists for this profile and job");
        }

        InterviewPrepWorkspace workspace = new InterviewPrepWorkspace(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                profile.id(),
                job.id(),
                request.applicationId());

        if (request.companyContext() != null) {
            workspace.setCompanyContextJson(mapper.toJson(request.companyContext()));
        }
        if (request.interviewMeta() != null) {
            workspace.setInterviewMetaJson(mapper.toJson(request.interviewMeta()));
        }

        InterviewPrepWorkspace saved = prepRepository.saveWorkspace(workspace);
        publishDomainEvents(saved);
        return mapper.toResponse(saved, profile, job);
    }

    @Transactional(readOnly = true)
    public PrepWorkspaceResponse getPrep(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        return toEnrichedResponse(principal, workspace);
    }

    @Transactional
    public PrepWorkspaceResponse updateMetadata(
            UserPrincipal principal, UUID prepId, UpdatePrepMetadataRequest request) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        if (request == null) {
            throw ApiException.badRequest("Request body is required");
        }
        if (request.companyContext() != null) {
            workspace.setCompanyContextJson(mapper.toJson(request.companyContext()));
        }
        if (request.interviewMeta() != null) {
            workspace.setInterviewMetaJson(mapper.toJson(request.interviewMeta()));
        }
        InterviewPrepWorkspace saved = prepRepository.saveWorkspace(workspace);
        publishDomainEvents(saved);
        return toEnrichedResponse(principal, saved);
    }

    @Transactional(readOnly = true)
    public List<PrepWorkspaceSummaryResponse> listPrep(UserPrincipal principal) {
        return prepRepository.listByOwner(principal.getTenantId(), principal.getUserId()).stream()
                .map(mapper::toSummary)
                .toList();
    }

    @Transactional
    public void deletePrep(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        workspace.archive();
        prepRepository.saveWorkspace(workspace);
        publishDomainEvents(workspace);
    }

    @Transactional(readOnly = true)
    public ProgressSummaryResponse progress(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<InterviewQuestion> questions =
                prepRepository.listQuestions(principal.getTenantId(), workspace.getId());
        long prepared = questions.stream().filter(InterviewQuestion::isPreparedFlag).count();
        List<LearningPlanItem> learning =
                prepRepository.listLearningItems(principal.getTenantId(), workspace.getId());
        long learningDone = learning.stream()
                .filter(i -> i.getStatus() == LearningItemStatus.DONE)
                .count();
        List<MockInterviewSession> mocks =
                mockRepository.listByWorkspace(principal.getTenantId(), workspace.getId());
        long mocksCompleted = mocks.stream()
                .filter(m -> m.getStatus() == MockSessionStatus.COMPLETED)
                .count();
        return mapper.toProgress(
                workspace,
                questions.size(),
                (int) prepared,
                learning.size(),
                (int) learningDone,
                mocks.size(),
                (int) mocksCompleted);
    }

    /**
     * Returns stored readiness fields only (scoring algorithm is a later phase).
     */
    @Transactional(readOnly = true)
    public ReadinessStatusResponse readiness(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        return mapper.toReadiness(workspace);
    }

    @Transactional
    public GeneratedQuestionSetResponse generateQuestions(
            UserPrincipal principal, UUID prepId, GenerateQuestionsRequest request) {
        Instant started = Instant.now();
        try {
            InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
            ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
            JobSnapshot job = jobQueryPort
                    .findJob(principal.getTenantId(), workspace.getJobId())
                    .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));

            boolean replace = request == null || request.replaceExisting() == null || request.replaceExisting();
            List<InterviewQuestion> existing =
                    prepRepository.listQuestions(principal.getTenantId(), workspace.getId());
            if (!existing.isEmpty() && replace) {
                for (InterviewQuestion q : existing) {
                    q.softDelete();
                }
                prepRepository.saveQuestions(existing);
            } else if (!existing.isEmpty() && !replace) {
                throw ApiException.conflict("Questions already exist for this workspace; set replaceExisting=true");
            }

            workspace.markGenerating();
            prepRepository.saveWorkspace(workspace);
            publishDomainEvents(workspace);

            QuestionSelectionCriteria criteria = buildCriteria(profile, job, request);
            List<SelectedCatalogQuestion> selected = questionEngine.select(criteria);

            List<InterviewQuestion> persisted = new ArrayList<>();
            for (SelectedCatalogQuestion s : selected) {
                InterviewQuestion q = new InterviewQuestion(
                        UUID.randomUUID(),
                        principal.getTenantId(),
                        workspace.getId(),
                        s.category(),
                        s.difficulty(),
                        s.body(),
                        QuestionSource.DETERMINISTIC,
                        ConfidenceLevel.HIGH,
                        s.rankOrder());
                q.setTagsJson(mapper.toJson(s.tags()));
                persisted.add(q);
            }
            persisted = prepRepository.saveQuestions(persisted);

            workspace.markReady(AiStatus.NONE);
            prepRepository.saveWorkspace(workspace);
            publishDomainEvents(workspace);

            metrics.recordQuestionGeneration(
                    true, Duration.between(started, Instant.now()), persisted.size());
            return new GeneratedQuestionSetResponse(
                    workspace.getId(),
                    persisted.size(),
                    persisted.stream().map(mapper::toQuestionResponse).toList());
        } catch (RuntimeException e) {
            metrics.recordQuestionGeneration(false, Duration.between(started, Instant.now()), 0);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public PreviewQuestionSetResponse previewQuestions(
            UserPrincipal principal, PreviewQuestionsRequest request) {
        ProfileSnapshot profile = profileQueryPort.getProfile(principal, request.profileId());
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), request.jobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + request.jobId()));

        GenerateQuestionsRequest filters = new GenerateQuestionsRequest(
                request.maxQuestions(),
                request.seed(),
                request.categories(),
                request.difficulties(),
                request.technologies(),
                null);
        List<SelectedCatalogQuestion> selected = questionEngine.select(buildCriteria(profile, job, filters));
        return new PreviewQuestionSetResponse(
                profile.id(),
                job.id(),
                selected.size(),
                selected.stream().map(mapper::toPreview).toList());
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> listQuestions(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        return prepRepository.listQuestions(principal.getTenantId(), workspace.getId()).stream()
                .map(mapper::toQuestionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CatalogMetadataResponse catalogMetadata() {
        return new CatalogMetadataResponse(
                questionCatalog.categories(),
                questionCatalog.technologies(),
                questionCatalog.difficulties(),
                questionCatalog.experienceLevels());
    }

    /**
     * AI enrichment of existing deterministic questions. Original question body is never replaced.
     */
    @Transactional
    public EnrichmentBatchResponse enrichQuestions(
            UserPrincipal principal, UUID prepId, EnrichQuestionsRequest request) {
        Instant started = Instant.now();
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<InterviewQuestion> questions =
                prepRepository.listQuestions(principal.getTenantId(), workspace.getId());
        if (questions.isEmpty()) {
            throw ApiException.badRequest("Generate deterministic questions before AI enrichment");
        }

        ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));

        boolean force = request != null && Boolean.TRUE.equals(request.force());
        int max = request != null && request.maxQuestions() != null
                ? Math.min(request.maxQuestions(), enrichTopK)
                : enrichTopK;

        List<InterviewQuestion> targets = questions.stream()
                .sorted(Comparator.comparingInt(InterviewQuestion::getRankOrder))
                .filter(q -> force
                        || prepRepository
                                .findEnrichmentByQuestion(principal.getTenantId(), q.getId())
                                .isEmpty())
                .limit(max)
                .toList();

        String profileSummary = profile.displayName()
                + " | "
                + profile.headline()
                + " | seniority="
                + profile.seniority()
                + " | skills="
                + (profile.skillNames() == null ? "" : String.join(", ", profile.skillNames()));
        String jobSummary = job.title()
                + " @ "
                + job.company()
                + " | "
                + (job.description() == null ? "" : job.description());
        String skills = String.join(
                ", ",
                QuestionSelectionCriteria.normalizeSkillList(
                        java.util.stream.Stream.concat(
                                        profile.skillNames() == null
                                                ? List.<String>of().stream()
                                                : profile.skillNames().stream(),
                                        job.skillNames() == null
                                                ? List.<String>of().stream()
                                                : job.skillNames().stream())
                                .toList()));
        String experience = profile.seniority() != null
                ? profile.seniority()
                : (job.seniority() == null ? "MID" : job.seniority());

        List<QuestionEnrichmentResponse> results = new ArrayList<>();
        int failed = 0;
        for (InterviewQuestion q : targets) {
            Optional<QuestionEnrichmentResult> ai = interviewAIPort.enrichQuestion(new QuestionEnrichmentCommand(
                    q.getBody(),
                    q.getCategory(),
                    q.getDifficulty(),
                    profileSummary,
                    jobSummary,
                    skills,
                    experience));
            if (ai.isEmpty()) {
                failed++;
                continue;
            }
            QuestionEnrichmentResult r = ai.get();
            InterviewAiAuditEntry audit = auditRepository.save(new InterviewAiAuditEntry(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    null,
                    "interview.enrich_question",
                    r.providerId(),
                    r.promptName(),
                    r.promptVersion(),
                    r.requestId(),
                    r.tokensUsed(),
                    "questionId=" + q.getId()));

            QuestionEnrichment enrichment = prepRepository
                    .findEnrichmentByQuestion(principal.getTenantId(), q.getId())
                    .orElseGet(() -> new QuestionEnrichment(
                            UUID.randomUUID(),
                            principal.getTenantId(),
                            q.getId(),
                            workspace.getId(),
                            r.confidence()));
            enrichment.applyEnrichment(
                    r.improvedWording(),
                    mapper.toJson(r.followUpQuestions()),
                    mapper.toJson(r.interviewHints()),
                    mapper.toJson(r.discussionTopics()),
                    r.difficultyExplanation(),
                    r.questionIntent(),
                    r.confidence(),
                    r.providerId(),
                    r.promptName(),
                    r.promptVersion(),
                    audit.getId());
            enrichment = prepRepository.saveEnrichment(enrichment);
            results.add(mapper.toEnrichmentResponse(enrichment, q.getBody()));
        }

        AiStatus status = results.isEmpty() && failed > 0
                ? AiStatus.DEGRADED
                : (failed > 0 ? AiStatus.DEGRADED : (results.isEmpty() ? workspace.getAiStatus() : AiStatus.FULL));
        if (status == AiStatus.DEGRADED) {
            workspace.markAiDegraded("partial or failed enrichment failed=" + failed);
        } else if (status == AiStatus.FULL) {
            workspace.markReady(AiStatus.FULL);
        }
        prepRepository.saveWorkspace(workspace);
        publishDomainEvents(workspace);

        metrics.recordEnrichment(
                failed == 0 || !results.isEmpty(),
                Duration.between(started, Instant.now()),
                results.size());
        return new EnrichmentBatchResponse(
                workspace.getId(), targets.size(), results.size(), failed, workspace.getAiStatus(), results);
    }

    @Transactional(readOnly = true)
    public List<QuestionEnrichmentResponse> listEnrichments(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        Map<UUID, InterviewQuestion> byId = prepRepository
                .listQuestions(principal.getTenantId(), workspace.getId())
                .stream()
                .collect(Collectors.toMap(InterviewQuestion::getId, Function.identity(), (a, b) -> a));
        return prepRepository.listEnrichments(principal.getTenantId(), workspace.getId()).stream()
                .map(e -> {
                    InterviewQuestion q = byId.get(e.getQuestionId());
                    return mapper.toEnrichmentResponse(e, q == null ? null : q.getBody());
                })
                .toList();
    }

    @Transactional
    public EnrichmentBatchResponse reEnrichQuestions(
            UserPrincipal principal, UUID prepId, EnrichQuestionsRequest request) {
        EnrichQuestionsRequest forced = new EnrichQuestionsRequest(
                request == null ? null : request.maxQuestions(), true);
        return enrichQuestions(principal, prepId, forced);
    }

    /**
     * AI model answers for deterministic questions. Stored separately; never mutates question body.
     */
    @Transactional
    public ModelAnswerBatchResponse generateModelAnswers(
            UserPrincipal principal, UUID prepId, GenerateModelAnswersRequest request) {
        Instant started = Instant.now();
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<InterviewQuestion> questions =
                prepRepository.listQuestions(principal.getTenantId(), workspace.getId());
        if (questions.isEmpty()) {
            throw ApiException.badRequest("Generate deterministic questions before model answers");
        }

        ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));

        boolean force = request != null && Boolean.TRUE.equals(request.force());
        int max = request != null && request.maxQuestions() != null
                ? Math.min(request.maxQuestions(), modelAnswerTopK)
                : modelAnswerTopK;

        List<InterviewQuestion> targets = questions.stream()
                .sorted(Comparator.comparingInt(InterviewQuestion::getRankOrder))
                .filter(q -> force
                        || prepRepository
                                .findModelAnswerByQuestion(principal.getTenantId(), q.getId())
                                .isEmpty())
                .limit(max)
                .toList();

        AiContext ctx = buildAiContext(profile, job);
        List<ModelAnswerResponse> results = new ArrayList<>();
        int failed = 0;
        for (InterviewQuestion q : targets) {
            Optional<ModelAnswerResult> ai = interviewAIPort.generateModelAnswer(toModelAnswerCommand(ctx, q, principal));
            if (ai.isEmpty()) {
                failed++;
                continue;
            }
            ModelAnswerResult r = ai.get();
            if (r.body() == null || r.body().isBlank()) {
                failed++;
                continue;
            }

            InterviewAiAuditEntry audit = auditRepository.save(new InterviewAiAuditEntry(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    null,
                    "interview.model_answer",
                    r.providerId(),
                    r.promptName(),
                    r.promptVersion(),
                    r.requestId(),
                    r.tokensUsed(),
                    "questionId=" + q.getId()));

            ModelAnswer answer = prepRepository
                    .findModelAnswerByQuestion(principal.getTenantId(), q.getId())
                    .orElseGet(() -> new ModelAnswer(
                            UUID.randomUUID(),
                            principal.getTenantId(),
                            q.getId(),
                            workspace.getId(),
                            r.body(),
                            r.confidence()));
            answer.setWorkspaceId(workspace.getId());
            answer.applyModelAnswer(
                    r.body(),
                    mapper.toJson(r.keyDiscussionPoints()),
                    mapper.toJson(r.importantConcepts()),
                    mapper.toJson(r.commonMistakes()),
                    mapper.toJson(r.followUpTopics()),
                    r.suggestedDurationSec(),
                    r.confidence(),
                    r.providerId(),
                    r.promptName(),
                    r.promptVersion(),
                    audit.getId());
            answer = prepRepository.saveModelAnswer(answer);
            results.add(mapper.toModelAnswerResponse(answer, q));
        }

        updateWorkspaceAiStatus(workspace, results.size(), failed);
        prepRepository.saveWorkspace(workspace);
        publishDomainEvents(workspace);

        metrics.recordModelAnswer(
                failed == 0 || !results.isEmpty(),
                Duration.between(started, Instant.now()),
                results.size());
        return new ModelAnswerBatchResponse(
                workspace.getId(), targets.size(), results.size(), failed, workspace.getAiStatus(), results);
    }

    @Transactional
    public ModelAnswerResponse generateModelAnswerForQuestion(
            UserPrincipal principal, UUID prepId, UUID questionId, GenerateModelAnswersRequest request) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        InterviewQuestion question = prepRepository
                .findQuestion(principal.getTenantId(), questionId)
                .orElseThrow(() -> ApiException.notFound("Question not found: " + questionId));
        if (!workspace.getId().equals(question.getWorkspaceId())) {
            throw ApiException.notFound("Question not found in workspace: " + questionId);
        }

        // Default: return cached when present unless force=true
        boolean force = request != null && Boolean.TRUE.equals(request.force());
        if (!force) {
            Optional<ModelAnswer> existing =
                    prepRepository.findModelAnswerByQuestion(principal.getTenantId(), questionId);
            if (existing.isPresent()) {
                return mapper.toModelAnswerResponse(existing.get(), question);
            }
        }

        return generateSingleModelAnswer(principal, workspace, question);
    }

    @Transactional(readOnly = true)
    public List<ModelAnswerResponse> listModelAnswers(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        List<InterviewQuestion> questions =
                prepRepository.listQuestions(principal.getTenantId(), workspace.getId());
        Map<UUID, InterviewQuestion> byId = questions.stream()
                .collect(Collectors.toMap(InterviewQuestion::getId, Function.identity(), (a, b) -> a));
        List<UUID> ids = questions.stream().map(InterviewQuestion::getId).toList();
        return prepRepository.listModelAnswersForQuestions(principal.getTenantId(), ids).stream()
                .map(a -> mapper.toModelAnswerResponse(a, byId.get(a.getQuestionId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ModelAnswerResponse getModelAnswer(UserPrincipal principal, UUID prepId, UUID questionId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        InterviewQuestion question = prepRepository
                .findQuestion(principal.getTenantId(), questionId)
                .orElseThrow(() -> ApiException.notFound("Question not found: " + questionId));
        if (!workspace.getId().equals(question.getWorkspaceId())) {
            throw ApiException.notFound("Question not found in workspace: " + questionId);
        }
        ModelAnswer answer = prepRepository
                .findModelAnswerByQuestion(principal.getTenantId(), questionId)
                .orElseThrow(() -> ApiException.notFound("Model answer not found for question: " + questionId));
        return mapper.toModelAnswerResponse(answer, question);
    }

    @Transactional
    public ModelAnswerBatchResponse regenerateModelAnswers(
            UserPrincipal principal, UUID prepId, GenerateModelAnswersRequest request) {
        GenerateModelAnswersRequest forced = new GenerateModelAnswersRequest(
                request == null ? null : request.maxQuestions(), true);
        return generateModelAnswers(principal, prepId, forced);
    }

    private ModelAnswerResponse generateSingleModelAnswer(
            UserPrincipal principal, InterviewPrepWorkspace workspace, InterviewQuestion question) {
        ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));
        AiContext ctx = buildAiContext(profile, job);

        ModelAnswerResult r = interviewAIPort
                .generateModelAnswer(toModelAnswerCommand(ctx, question, principal))
                .orElseThrow(() -> new ApiException(
                        ErrorCode.AI_PROVIDER_ERROR,
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Model answer generation unavailable"));

        InterviewAiAuditEntry audit = auditRepository.save(new InterviewAiAuditEntry(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                null,
                "interview.model_answer",
                r.providerId(),
                r.promptName(),
                r.promptVersion(),
                r.requestId(),
                r.tokensUsed(),
                "questionId=" + question.getId()));

        ModelAnswer answer = prepRepository
                .findModelAnswerByQuestion(principal.getTenantId(), question.getId())
                .orElseGet(() -> new ModelAnswer(
                        UUID.randomUUID(),
                        principal.getTenantId(),
                        question.getId(),
                        workspace.getId(),
                        r.body(),
                        r.confidence()));
        answer.setWorkspaceId(workspace.getId());
        answer.applyModelAnswer(
                r.body(),
                mapper.toJson(r.keyDiscussionPoints()),
                mapper.toJson(r.importantConcepts()),
                mapper.toJson(r.commonMistakes()),
                mapper.toJson(r.followUpTopics()),
                r.suggestedDurationSec(),
                r.confidence(),
                r.providerId(),
                r.promptName(),
                r.promptVersion(),
                audit.getId());
        answer = prepRepository.saveModelAnswer(answer);
        updateWorkspaceAiStatus(workspace, 1, 0);
        prepRepository.saveWorkspace(workspace);
        publishDomainEvents(workspace);
        return mapper.toModelAnswerResponse(answer, question);
    }

    private ModelAnswerCommand toModelAnswerCommand(
            AiContext ctx, InterviewQuestion question, UserPrincipal principal) {
        Optional<QuestionEnrichment> enrichment =
                prepRepository.findEnrichmentByQuestion(principal.getTenantId(), question.getId());
        String enrichedWording = enrichment.map(QuestionEnrichment::getImprovedWording).orElse("");
        String enrichmentHints = enrichment
                .map(e -> {
                    StringBuilder sb = new StringBuilder();
                    if (e.getQuestionIntent() != null) {
                        sb.append("intent=").append(e.getQuestionIntent()).append("; ");
                    }
                    if (e.getDifficultyExplanation() != null) {
                        sb.append("difficulty=").append(e.getDifficultyExplanation()).append("; ");
                    }
                    if (e.getInterviewHintsJson() != null) {
                        sb.append("hints=").append(e.getInterviewHintsJson()).append("; ");
                    }
                    if (e.getDiscussionTopicsJson() != null) {
                        sb.append("topics=").append(e.getDiscussionTopicsJson());
                    }
                    return sb.toString();
                })
                .orElse("");
        String technology = firstTagOrSkills(question, ctx.skills());
        return new ModelAnswerCommand(
                question.getBody(),
                enrichedWording,
                question.getCategory(),
                question.getDifficulty(),
                technology,
                ctx.profileSummary(),
                ctx.jobSummary(),
                ctx.skills(),
                ctx.experience(),
                enrichmentHints);
    }

    private String firstTagOrSkills(InterviewQuestion question, String skills) {
        List<String> tags = mapper.readStringList(question.getTagsJson());
        if (tags != null && !tags.isEmpty()) {
            return tags.getFirst();
        }
        if (skills == null || skills.isBlank()) {
            return "";
        }
        int comma = skills.indexOf(',');
        return comma < 0 ? skills.trim() : skills.substring(0, comma).trim();
    }

    /**
     * Submit a practice answer; optionally evaluate immediately (default true).
     * Never mutates question, enrichment, or model answer.
     */
    @Transactional
    public PracticeEvaluationResponse submitPracticeAnswer(
            UserPrincipal principal, UUID prepId, UUID questionId, SubmitPracticeRequest request) {
        Instant started = Instant.now();
        if (request == null || request.answerText() == null || request.answerText().isBlank()) {
            throw ApiException.badRequest("answerText is required");
        }
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        InterviewQuestion question = requireQuestionInWorkspace(principal, workspace, questionId);

        PracticeAnswer practice = new PracticeAnswer(
                UUID.randomUUID(),
                principal.getTenantId(),
                question.getId(),
                workspace.getId(),
                principal.getUserId(),
                request.answerText());
        practice = prepRepository.savePracticeAnswer(practice);

        boolean evaluate = request.evaluate() == null || Boolean.TRUE.equals(request.evaluate());
        if (evaluate) {
            PracticeEvaluationResponse response =
                    evaluatePracticeAnswerInternal(principal, workspace, question, practice, false);
            boolean heuristic = "heuristic".equalsIgnoreCase(response.aiProvider());
            metrics.recordPracticeCritique(true, Duration.between(started, Instant.now()), heuristic);
            return response;
        }
        return mapper.toPracticeEvaluationResponse(practice, question);
    }

    @Transactional
    public PracticeEvaluationResponse evaluatePracticeAnswer(
            UserPrincipal principal, UUID prepId, UUID practiceId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        PracticeAnswer practice = requireAccessiblePractice(principal, workspace, practiceId);
        if (practice.isEvaluated()) {
            InterviewQuestion question = requireQuestionInWorkspace(
                    principal, workspace, practice.getQuestionId());
            return mapper.toPracticeEvaluationResponse(practice, question);
        }
        InterviewQuestion question =
                requireQuestionInWorkspace(principal, workspace, practice.getQuestionId());
        return evaluatePracticeAnswerInternal(principal, workspace, question, practice, false);
    }

    @Transactional
    public PracticeEvaluationResponse reEvaluatePracticeAnswer(
            UserPrincipal principal, UUID prepId, UUID practiceId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        PracticeAnswer practice = requireAccessiblePractice(principal, workspace, practiceId);
        InterviewQuestion question =
                requireQuestionInWorkspace(principal, workspace, practice.getQuestionId());
        return evaluatePracticeAnswerInternal(principal, workspace, question, practice, true);
    }

    @Transactional(readOnly = true)
    public List<PracticeEvaluationResponse> listPracticeEvaluations(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        Map<UUID, InterviewQuestion> byId = prepRepository
                .listQuestions(principal.getTenantId(), workspace.getId())
                .stream()
                .collect(Collectors.toMap(InterviewQuestion::getId, Function.identity(), (a, b) -> a));
        return prepRepository.listPracticeAnswersByWorkspace(principal.getTenantId(), workspace.getId()).stream()
                .filter(p -> isElevated(principal) || p.getAuthorUserId().equals(principal.getUserId()))
                .map(p -> mapper.toPracticeEvaluationResponse(p, byId.get(p.getQuestionId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PracticeEvaluationResponse> listPracticeHistory(
            UserPrincipal principal, UUID prepId, UUID questionId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        InterviewQuestion question = requireQuestionInWorkspace(principal, workspace, questionId);
        List<PracticeAnswer> history = isElevated(principal)
                ? prepRepository.listPracticeAnswersByQuestion(principal.getTenantId(), questionId)
                : prepRepository.listPracticeAnswersByQuestionAndAuthor(
                        principal.getTenantId(), questionId, principal.getUserId());
        return history.stream()
                .map(p -> mapper.toPracticeEvaluationResponse(p, question))
                .toList();
    }

    @Transactional(readOnly = true)
    public PracticeEvaluationResponse getPracticeEvaluation(
            UserPrincipal principal, UUID prepId, UUID practiceId) {
        InterviewPrepWorkspace workspace = requireAccessible(principal, prepId);
        PracticeAnswer practice = requireAccessiblePractice(principal, workspace, practiceId);
        InterviewQuestion question =
                requireQuestionInWorkspace(principal, workspace, practice.getQuestionId());
        return mapper.toPracticeEvaluationResponse(practice, question);
    }

    private PracticeEvaluationResponse evaluatePracticeAnswerInternal(
            UserPrincipal principal,
            InterviewPrepWorkspace workspace,
            InterviewQuestion question,
            PracticeAnswer practice,
            boolean force) {
        if (!force && practice.isEvaluated()) {
            return mapper.toPracticeEvaluationResponse(practice, question);
        }

        ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));
        AiContext ctx = buildAiContext(profile, job);

        Optional<ModelAnswer> modelAnswer =
                prepRepository.findModelAnswerByQuestion(principal.getTenantId(), question.getId());
        String modelBody = modelAnswer.map(ModelAnswer::getBody).orElse("");
        String enrichedWording = prepRepository
                .findEnrichmentByQuestion(principal.getTenantId(), question.getId())
                .map(QuestionEnrichment::getImprovedWording)
                .orElse("");

        final String userAnswerText = practice.getAnswerText();
        Optional<PracticeCritiqueResult> ai = interviewAIPort.critiquePracticeAnswer(new PracticeCritiqueCommand(
                question.getBody(),
                enrichedWording,
                modelBody,
                userAnswerText,
                question.getCategory(),
                question.getDifficulty(),
                ctx.profileSummary(),
                ctx.jobSummary(),
                ctx.skills(),
                ctx.experience()));

        PracticeCritiqueResult r = ai.orElseGet(() -> heuristicCritique(userAnswerText, modelBody));

        InterviewAiAuditEntry audit = auditRepository.save(new InterviewAiAuditEntry(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                null,
                "interview.critique_answer",
                r.providerId(),
                r.promptName(),
                r.promptVersion(),
                r.requestId(),
                r.tokensUsed(),
                "practiceId=" + practice.getId() + ";questionId=" + question.getId()));

        Map<String, Object> rubric = Map.of(
                "overall", r.overallScore(),
                "technicalAccuracy", r.technicalAccuracy(),
                "completeness", r.completeness(),
                "communicationQuality", r.communicationQuality());

        practice.setWorkspaceId(workspace.getId());
        practice.applyCritique(
                r.overallScore(),
                r.technicalAccuracy(),
                r.completeness(),
                r.communicationQuality(),
                r.evaluationSummary(),
                mapper.toJson(rubric),
                mapper.toJson(r.strengths()),
                mapper.toJson(r.weaknesses()),
                mapper.toJson(r.missingConcepts()),
                mapper.toJson(r.improvementSuggestions()),
                mapper.toJson(r.followUpPractice()),
                r.confidence(),
                r.providerId(),
                r.promptName(),
                r.promptVersion(),
                audit.getId(),
                modelAnswer.map(ModelAnswer::getId).orElse(null));
        PracticeAnswer saved = prepRepository.savePracticeAnswer(practice);

        if (ai.isEmpty()) {
            workspace.markAiDegraded("practice critique used heuristic fallback");
        } else if (r.confidence() != ConfidenceLevel.LOW) {
            workspace.markReady(AiStatus.FULL);
        }
        prepRepository.saveWorkspace(workspace);
        publishDomainEvents(workspace);

        return mapper.toPracticeEvaluationResponse(saved, question);
    }

    /**
     * Deterministic fallback when AI critique is unavailable (NFR: degrade gracefully).
     */
    private PracticeCritiqueResult heuristicCritique(String userAnswer, String modelAnswer) {
        String user = userAnswer == null ? "" : userAnswer.toLowerCase();
        String model = modelAnswer == null ? "" : modelAnswer.toLowerCase();
        int lengthScore = Math.min(100, Math.max(20, user.length() / 4));
        double overlap = 40.0;
        if (!model.isBlank() && !user.isBlank()) {
            String[] tokens = model.split("[^a-z0-9+#.]+");
            int hits = 0;
            int total = 0;
            for (String t : tokens) {
                if (t.length() < 4) {
                    continue;
                }
                total++;
                if (user.contains(t)) {
                    hits++;
                }
            }
            if (total > 0) {
                overlap = 100.0 * hits / total;
            }
        }
        double overall = Math.round((0.45 * lengthScore + 0.55 * overlap) * 10.0) / 10.0;
        overall = Math.min(100, Math.max(0, overall));
        return new PracticeCritiqueResult(
                overall,
                overall,
                Math.max(0, overall - 5),
                Math.min(100, overall + 5),
                "Heuristic critique (AI unavailable): scored by length and keyword overlap with model answer.",
                List.of("Answer submitted and preserved for re-evaluation"),
                List.of("AI critique unavailable — scores are approximate"),
                List.of(),
                List.of("Retry evaluation when AI is available", "Compare your answer with the model answer"),
                List.of("Re-practice the same question after reviewing the model answer"),
                ConfidenceLevel.LOW,
                "heuristic",
                "interview.intelligence.critique_answer",
                "heuristic-1.0.0",
                null,
                0);
    }

    private InterviewQuestion requireQuestionInWorkspace(
            UserPrincipal principal, InterviewPrepWorkspace workspace, UUID questionId) {
        InterviewQuestion question = prepRepository
                .findQuestion(principal.getTenantId(), questionId)
                .orElseThrow(() -> ApiException.notFound("Question not found: " + questionId));
        if (!workspace.getId().equals(question.getWorkspaceId())) {
            throw ApiException.notFound("Question not found in workspace: " + questionId);
        }
        return question;
    }

    private PracticeAnswer requireAccessiblePractice(
            UserPrincipal principal, InterviewPrepWorkspace workspace, UUID practiceId) {
        PracticeAnswer practice = prepRepository
                .findPracticeAnswer(principal.getTenantId(), practiceId)
                .orElseThrow(() -> ApiException.notFound("Practice answer not found: " + practiceId));
        if (practice.getWorkspaceId() != null && !workspace.getId().equals(practice.getWorkspaceId())) {
            throw ApiException.notFound("Practice answer not found in workspace: " + practiceId);
        }
        // If workspace_id not set yet, verify via question
        if (practice.getWorkspaceId() == null) {
            InterviewQuestion q = prepRepository
                    .findQuestion(principal.getTenantId(), practice.getQuestionId())
                    .orElseThrow(() -> ApiException.notFound("Practice answer not found: " + practiceId));
            if (!workspace.getId().equals(q.getWorkspaceId())) {
                throw ApiException.notFound("Practice answer not found in workspace: " + practiceId);
            }
        }
        if (!isElevated(principal) && !practice.getAuthorUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's practice answers");
        }
        return practice;
    }

    private void updateWorkspaceAiStatus(InterviewPrepWorkspace workspace, int success, int failed) {
        AiStatus status = success == 0 && failed > 0
                ? AiStatus.DEGRADED
                : (failed > 0 ? AiStatus.DEGRADED : (success == 0 ? workspace.getAiStatus() : AiStatus.FULL));
        if (status == AiStatus.DEGRADED) {
            workspace.markAiDegraded("partial or failed AI generation failed=" + failed);
        } else if (status == AiStatus.FULL) {
            workspace.markReady(AiStatus.FULL);
        }
    }

    private AiContext buildAiContext(ProfileSnapshot profile, JobSnapshot job) {
        String profileSummary = profile.displayName()
                + " | "
                + profile.headline()
                + " | seniority="
                + profile.seniority()
                + " | skills="
                + (profile.skillNames() == null ? "" : String.join(", ", profile.skillNames()));
        String jobSummary = job.title()
                + " @ "
                + job.company()
                + " | "
                + (job.description() == null ? "" : job.description());
        String skills = String.join(
                ", ",
                QuestionSelectionCriteria.normalizeSkillList(
                        java.util.stream.Stream.concat(
                                        profile.skillNames() == null
                                                ? List.<String>of().stream()
                                                : profile.skillNames().stream(),
                                        job.skillNames() == null
                                                ? List.<String>of().stream()
                                                : job.skillNames().stream())
                                .toList()));
        String experience = profile.seniority() != null
                ? profile.seniority()
                : (job.seniority() == null ? "MID" : job.seniority());
        return new AiContext(profileSummary, jobSummary, skills, experience);
    }

    private record AiContext(String profileSummary, String jobSummary, String skills, String experience) {
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private QuestionSelectionCriteria buildCriteria(
            ProfileSnapshot profile, JobSnapshot job, GenerateQuestionsRequest request) {
        int max = request == null || request.maxQuestions() == null
                ? QuestionSelectionCriteria.DEFAULT_MAX
                : request.maxQuestions();
        Long seed = request == null ? null : request.seed();
        Set<QuestionCategory> categories = request == null || request.categories() == null
                ? Set.of()
                : new HashSet<>(request.categories());
        Set<Difficulty> difficulties = request == null || request.difficulties() == null
                ? Set.of()
                : new HashSet<>(request.difficulties());
        Set<String> techFilter = request == null || request.technologies() == null
                ? Set.of()
                : QuestionSelectionCriteria.normalizeSkillList(request.technologies());

        ExperienceLevel level = ExperienceLevel.fromSeniorityOrYears(
                profile.seniority() != null ? profile.seniority() : job.seniority(),
                profile.yearsExperience());

        return new QuestionSelectionCriteria(
                job.title(),
                job.description(),
                QuestionSelectionCriteria.normalizeSkillList(
                        job.skillNames() == null ? List.of() : job.skillNames()),
                QuestionSelectionCriteria.normalizeSkillList(
                        profile.skillNames() == null ? List.of() : profile.skillNames()),
                level,
                categories,
                difficulties,
                techFilter,
                max,
                seed);
    }

    private PrepWorkspaceResponse toEnrichedResponse(UserPrincipal principal, InterviewPrepWorkspace workspace) {
        ProfileSnapshot profile = null;
        JobSnapshot job = null;
        try {
            profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
        } catch (RuntimeException ignored) {
            // soft enrich — workspace still returned
        }
        job = jobQueryPort.findJob(principal.getTenantId(), workspace.getJobId()).orElse(null);
        return mapper.toResponse(workspace, profile, job);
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
}
