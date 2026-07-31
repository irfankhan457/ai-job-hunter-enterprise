package com.aijobhunter.interviewintelligence.application.service;

import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CreateMockSessionRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.MockQuestionItemDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.MockQuestionScoreDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.MockSessionResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.MockSessionSummaryDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.MockSessionSummaryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SubmitMockAnswerRequest;
import com.aijobhunter.interviewintelligence.application.mapper.InterviewIntelligenceMapper;
import com.aijobhunter.interviewintelligence.application.pipeline.DeterministicQuestionEngine;
import com.aijobhunter.interviewintelligence.application.pipeline.QuestionSelectionCriteria;
import com.aijobhunter.interviewintelligence.application.pipeline.SelectedCatalogQuestion;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.PracticeCritiqueCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.PracticeCritiqueResult;
import com.aijobhunter.interviewintelligence.application.port.InterviewAIPort.QuestionEnrichmentCommand;
import com.aijobhunter.interviewintelligence.application.port.InterviewIntelligenceMetrics;
import com.aijobhunter.interviewintelligence.application.port.JobQueryPort;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.interviewintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.interviewintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.interviewintelligence.domain.model.ConfidenceLevel;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.ExperienceLevel;
import com.aijobhunter.interviewintelligence.domain.model.InterviewAiAuditEntry;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.MockAnswer;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockMode;
import com.aijobhunter.interviewintelligence.domain.model.MockQuestionItem;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mock interview orchestration. Reuses deterministic question selection and practice critique AI;
 * does not reimplement enrichment/model-answer/critique engines.
 */
@Service
public class MockInterviewApplicationService {

    private final MockInterviewRepositoryPort mockRepository;
    private final InterviewPrepRepositoryPort prepRepository;
    private final InterviewAiAuditRepositoryPort auditRepository;
    private final ProfileQueryPort profileQueryPort;
    private final JobQueryPort jobQueryPort;
    private final DeterministicQuestionEngine questionEngine;
    private final InterviewAIPort interviewAIPort;
    private final InterviewIntelligenceMapper mapper;
    private final InterviewIntelligenceMetrics metrics;
    private final DomainEventPublisher domainEventPublisher;

    public MockInterviewApplicationService(
            MockInterviewRepositoryPort mockRepository,
            InterviewPrepRepositoryPort prepRepository,
            InterviewAiAuditRepositoryPort auditRepository,
            ProfileQueryPort profileQueryPort,
            JobQueryPort jobQueryPort,
            DeterministicQuestionEngine questionEngine,
            InterviewAIPort interviewAIPort,
            InterviewIntelligenceMapper mapper,
            InterviewIntelligenceMetrics metrics,
            DomainEventPublisher domainEventPublisher) {
        this.mockRepository = mockRepository;
        this.prepRepository = prepRepository;
        this.auditRepository = auditRepository;
        this.profileQueryPort = profileQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.questionEngine = questionEngine;
        this.interviewAIPort = interviewAIPort;
        this.mapper = mapper;
        this.metrics = metrics;
        this.domainEventPublisher = domainEventPublisher;
    }

    private void publishSessionEvents(MockInterviewSession session) {
        if (session != null) {
            domainEventPublisher.publishAll(session.pullDomainEvents());
        }
    }

    @Transactional
    public MockSessionResponse createSession(UserPrincipal principal, CreateMockSessionRequest request) {
        Instant started = Instant.now();
        if (request == null || request.prepId() == null) {
            throw ApiException.badRequest("prepId is required");
        }
        InterviewPrepWorkspace workspace = requireAccessiblePrep(principal, request.prepId());
        MockMode mode = request.mode() == null ? MockMode.STANDARD : request.mode();
        int count = request.questionCount() == null
                ? mode.defaultQuestionCount()
                : Math.min(30, Math.max(1, request.questionCount()));
        Integer timeLimit = request.timeLimitSec();

        Map<String, Object> config = new HashMap<>();
        config.put("mode", mode.name());
        config.put("questionCount", count);
        config.put("technologies", request.technologies() == null ? List.of() : request.technologies());
        config.put("difficulties", request.difficulties() == null ? List.of() : request.difficulties());
        config.put("experienceLevel", request.experienceLevel() == null ? null : request.experienceLevel().name());
        config.put("timeLimitSec", timeLimit);
        config.put("seed", request.seed());
        config.put("enrichQuestions", Boolean.TRUE.equals(request.enrichQuestions()));

        MockInterviewSession session = new MockInterviewSession(
                UUID.randomUUID(),
                principal.getTenantId(),
                workspace.getId(),
                principal.getUserId(),
                mode,
                mapper.toJson(config));
        session = mockRepository.saveSession(session);

        List<InterviewQuestion> questions = selectQuestions(principal, workspace, request, count);
        List<MockQuestionItem> items = new ArrayList<>();
        int ordinal = 0;
        for (InterviewQuestion q : questions) {
            if (Boolean.TRUE.equals(request.enrichQuestions())) {
                softEnrich(principal, workspace, q);
            }
            items.add(new MockQuestionItem(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    session.getId(),
                    q.getId(),
                    ordinal++,
                    q.getBody(),
                    timeLimit));
        }
        items = mockRepository.saveItems(items);
        session.markReady(items.size());
        session = mockRepository.saveSession(session);
        metrics.recordMockSession("create", true, Duration.between(started, Instant.now()));
        return toResponse(session, items, List.of(), null);
    }

    @Transactional
    public MockSessionResponse startSession(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        List<MockQuestionItem> items = mockRepository.listItems(principal.getTenantId(), sessionId);
        if (items.isEmpty()) {
            throw ApiException.badRequest("Session has no questions");
        }
        if (session.getStatus() == MockSessionStatus.CREATED) {
            session.markReady(items.size());
        }
        session.start();
        session = mockRepository.saveSession(session);
        return toResponse(session, items, listAnswers(principal, sessionId), null);
    }

    @Transactional(readOnly = true)
    public MockQuestionItemDto nextQuestion(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        if (session.getStatus() != MockSessionStatus.IN_PROGRESS
                && session.getStatus() != MockSessionStatus.PAUSED
                && session.getStatus() != MockSessionStatus.READY) {
            throw ApiException.badRequest("Session is not active: " + session.getStatus());
        }
        List<MockQuestionItem> items = mockRepository.listItems(principal.getTenantId(), sessionId);
        Map<UUID, MockAnswer> byItem = listAnswers(principal, sessionId).stream()
                .collect(Collectors.toMap(MockAnswer::getMockItemId, Function.identity(), (a, b) -> a));
        for (MockQuestionItem item : items) {
            if (!byItem.containsKey(item.getId())) {
                return toItemDto(item, false, null);
            }
        }
        throw ApiException.badRequest("No remaining questions; complete the session");
    }

    @Transactional
    public MockSessionResponse submitAnswer(
            UserPrincipal principal, UUID sessionId, SubmitMockAnswerRequest request) {
        if (request == null || request.mockItemId() == null || request.answerText() == null) {
            throw ApiException.badRequest("mockItemId and answerText are required");
        }
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        if (session.getStatus() != MockSessionStatus.IN_PROGRESS
                && session.getStatus() != MockSessionStatus.PAUSED) {
            if (session.getStatus() == MockSessionStatus.READY) {
                session.start();
            } else {
                throw ApiException.badRequest("Session is not accepting answers: " + session.getStatus());
            }
        }
        List<MockQuestionItem> items = mockRepository.listItems(principal.getTenantId(), sessionId);
        MockQuestionItem item = items.stream()
                .filter(i -> i.getId().equals(request.mockItemId()))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Mock item not found: " + request.mockItemId()));

        if (mockRepository.findAnswerByItem(principal.getTenantId(), item.getId()).isPresent()) {
            throw ApiException.conflict("Answer already submitted for this mock item");
        }

        InterviewPrepWorkspace workspace = requireAccessiblePrep(principal, session.getWorkspaceId());
        InterviewQuestion question = item.getQuestionId() == null
                ? null
                : prepRepository
                        .findQuestion(principal.getTenantId(), item.getQuestionId())
                        .orElse(null);

        // Store practice answer + critique via existing critique path (reuse AI, no new engine)
        PracticeAnswer practice = new PracticeAnswer(
                UUID.randomUUID(),
                principal.getTenantId(),
                item.getQuestionId() == null ? UUID.randomUUID() : item.getQuestionId(),
                workspace.getId(),
                principal.getUserId(),
                request.answerText());
        // If no real question id, still allow critique against snapshot only
        if (item.getQuestionId() != null) {
            practice = prepRepository.savePracticeAnswer(practice);
        }

        PracticeCritiqueResult critique = critiqueAnswer(principal, workspace, question, item, request.answerText());
        UUID auditId = null;
        if (critique.requestId() != null || critique.tokensUsed() != null) {
            InterviewAiAuditEntry audit = auditRepository.save(new InterviewAiAuditEntry(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    session.getId(),
                    "interview.mock_answer_critique",
                    critique.providerId(),
                    critique.promptName(),
                    critique.promptVersion(),
                    critique.requestId(),
                    critique.tokensUsed(),
                    "sessionId=" + sessionId + ";mockItemId=" + item.getId()));
            auditId = audit.getId();
        }

        if (item.getQuestionId() != null) {
            Map<String, Object> rubric = Map.of(
                    "overall", critique.overallScore(),
                    "technicalAccuracy", critique.technicalAccuracy(),
                    "completeness", critique.completeness(),
                    "communicationQuality", critique.communicationQuality());
            practice.applyCritique(
                    critique.overallScore(),
                    critique.technicalAccuracy(),
                    critique.completeness(),
                    critique.communicationQuality(),
                    critique.evaluationSummary(),
                    mapper.toJson(rubric),
                    mapper.toJson(critique.strengths()),
                    mapper.toJson(critique.weaknesses()),
                    mapper.toJson(critique.missingConcepts()),
                    mapper.toJson(critique.improvementSuggestions()),
                    mapper.toJson(critique.followUpPractice()),
                    critique.confidence(),
                    critique.providerId(),
                    critique.promptName(),
                    critique.promptVersion(),
                    auditId,
                    prepRepository
                            .findModelAnswerByQuestion(principal.getTenantId(), item.getQuestionId())
                            .map(ModelAnswer::getId)
                            .orElse(null));
            practice = prepRepository.savePracticeAnswer(practice);
        }

        MockAnswer answer = new MockAnswer(
                UUID.randomUUID(),
                principal.getTenantId(),
                sessionId,
                item.getId(),
                request.answerText(),
                request.durationSec());
        if (question != null) {
            answer.setCategory(question.getCategory().name());
        }
        if (item.getQuestionId() != null) {
            answer.setPracticeAnswerId(practice.getId());
        }
        Map<String, Object> feedback = new HashMap<>();
        feedback.put("overallScore", critique.overallScore());
        feedback.put("technicalAccuracy", critique.technicalAccuracy());
        feedback.put("completeness", critique.completeness());
        feedback.put("communicationQuality", critique.communicationQuality());
        feedback.put("summary", critique.evaluationSummary());
        feedback.put("strengths", critique.strengths());
        feedback.put("weaknesses", critique.weaknesses());
        feedback.put("missingConcepts", critique.missingConcepts());
        feedback.put("suggestions", critique.improvementSuggestions());
        feedback.put("followUpPractice", critique.followUpPractice());
        feedback.put("confidence", critique.confidence() == null ? null : critique.confidence().name());
        answer.applyScore(critique.overallScore(), mapper.toJson(feedback));
        mockRepository.saveAnswer(answer);

        session.advanceAfterAnswer(request.durationSec());
        session = mockRepository.saveSession(session);

        List<MockAnswer> answers = listAnswers(principal, sessionId);
        MockSessionSummaryDto summary = null;
        if (session.isComplete()) {
            summary = buildSummary(session, items, answers);
            session.complete(summary.averageScore() == null ? 0 : summary.averageScore(), mapper.toJson(summary));
            session = mockRepository.saveSession(session);
            publishSessionEvents(session);
        }
        return toResponse(session, items, answers, summary);
    }

    @Transactional
    public MockSessionResponse pause(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        session.pause();
        session = mockRepository.saveSession(session);
        return loadResponse(principal, session);
    }

    @Transactional
    public MockSessionResponse resume(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        session.resume();
        session = mockRepository.saveSession(session);
        return loadResponse(principal, session);
    }

    @Transactional
    public MockSessionResponse complete(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        List<MockQuestionItem> items = mockRepository.listItems(principal.getTenantId(), sessionId);
        List<MockAnswer> answers = listAnswers(principal, sessionId);
        MockSessionSummaryDto summary = buildSummary(session, items, answers);
        double score = summary.averageScore() == null ? 0 : summary.averageScore();
        session.complete(score, mapper.toJson(summary));
        session = mockRepository.saveSession(session);
        publishSessionEvents(session);
        return toResponse(session, items, answers, summary);
    }

    @Transactional
    public MockSessionResponse cancel(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        session.cancel();
        session = mockRepository.saveSession(session);
        return loadResponse(principal, session);
    }

    @Transactional(readOnly = true)
    public MockSessionResponse getSession(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        return loadResponse(principal, session);
    }

    @Transactional(readOnly = true)
    public MockSessionSummaryResponse sessionSummary(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = requireAccessibleSession(principal, sessionId);
        List<MockQuestionItem> items = mockRepository.listItems(principal.getTenantId(), sessionId);
        List<MockAnswer> answers = listAnswers(principal, sessionId);
        MockSessionSummaryDto summary = session.getSummaryJson() != null
                ? readSummary(session.getSummaryJson()).orElseGet(() -> buildSummary(session, items, answers))
                : buildSummary(session, items, answers);
        return new MockSessionSummaryResponse(
                session.getId(),
                session.getWorkspaceId(),
                session.getMode(),
                session.getStatus(),
                summary,
                session.getStartedAt(),
                session.getCompletedAt());
    }

    @Transactional(readOnly = true)
    public List<MockSessionResponse> historyByPrep(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = requireAccessiblePrep(principal, prepId);
        return mockRepository.listByWorkspace(principal.getTenantId(), workspace.getId()).stream()
                .filter(s -> isElevated(principal) || s.getOwnerUserId().equals(principal.getUserId()))
                .map(s -> loadResponse(principal, s))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MockSessionResponse> historyMine(UserPrincipal principal) {
        return mockRepository.listByOwner(principal.getTenantId(), principal.getUserId()).stream()
                .map(s -> loadResponse(principal, s))
                .toList();
    }

    private List<InterviewQuestion> selectQuestions(
            UserPrincipal principal,
            InterviewPrepWorkspace workspace,
            CreateMockSessionRequest request,
            int count) {
        List<InterviewQuestion> existing = prepRepository
                .listQuestions(principal.getTenantId(), workspace.getId())
                .stream()
                .filter(q -> !q.isHiddenFlag())
                .sorted(Comparator.comparingInt(InterviewQuestion::getRankOrder))
                .toList();

        Set<Difficulty> diffs = request.difficulties() == null
                ? Set.of()
                : new HashSet<>(request.difficulties());
        Set<String> techs = request.technologies() == null
                ? Set.of()
                : QuestionSelectionCriteria.normalizeSkillList(request.technologies());

        List<InterviewQuestion> filtered = existing.stream()
                .filter(q -> diffs.isEmpty() || diffs.contains(q.getDifficulty()))
                .filter(q -> techs.isEmpty()
                        || mapper.readStringList(q.getTagsJson()).stream()
                                .map(String::toLowerCase)
                                .anyMatch(t -> techs.stream().anyMatch(x -> x.equalsIgnoreCase(t))))
                .limit(count)
                .toList();

        if (filtered.size() >= count) {
            return filtered.subList(0, count);
        }

        // Top up from deterministic engine without replacing workspace bank
        ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), workspace.getJobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + workspace.getJobId()));
        ExperienceLevel level = request.experienceLevel() != null
                ? request.experienceLevel()
                : ExperienceLevel.fromSeniorityOrYears(
                        profile.seniority() != null ? profile.seniority() : job.seniority(),
                        profile.yearsExperience());
        QuestionSelectionCriteria criteria = new QuestionSelectionCriteria(
                job.title(),
                job.description(),
                QuestionSelectionCriteria.normalizeSkillList(
                        job.skillNames() == null ? List.of() : job.skillNames()),
                QuestionSelectionCriteria.normalizeSkillList(
                        profile.skillNames() == null ? List.of() : profile.skillNames()),
                level,
                Set.of(),
                diffs,
                techs,
                count,
                request.seed());
        List<SelectedCatalogQuestion> selected = questionEngine.select(criteria);
        List<InterviewQuestion> result = new ArrayList<>(filtered);
        Set<String> bodies = result.stream().map(InterviewQuestion::getBody).collect(Collectors.toSet());
        int rank = result.size();
        for (SelectedCatalogQuestion s : selected) {
            if (result.size() >= count) {
                break;
            }
            if (bodies.contains(s.body())) {
                continue;
            }
            InterviewQuestion q = new InterviewQuestion(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    workspace.getId(),
                    s.category(),
                    s.difficulty(),
                    s.body(),
                    QuestionSource.DETERMINISTIC,
                    ConfidenceLevel.HIGH,
                    rank++);
            q.setTagsJson(mapper.toJson(s.tags()));
            result.add(prepRepository.saveQuestion(q));
            bodies.add(s.body());
        }
        if (result.isEmpty()) {
            throw ApiException.badRequest("Unable to select questions for mock session");
        }
        return result.size() > count ? result.subList(0, count) : result;
    }

    private void softEnrich(UserPrincipal principal, InterviewPrepWorkspace workspace, InterviewQuestion q) {
        if (prepRepository.findEnrichmentByQuestion(principal.getTenantId(), q.getId()).isPresent()) {
            return;
        }
        try {
            ProfileSnapshot profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
            JobSnapshot job = jobQueryPort
                    .findJob(principal.getTenantId(), workspace.getJobId())
                    .orElse(null);
            if (job == null) {
                return;
            }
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
            interviewAIPort
                    .enrichQuestion(new QuestionEnrichmentCommand(
                            q.getBody(),
                            q.getCategory(),
                            q.getDifficulty(),
                            profile.displayName() + " | " + profile.headline(),
                            job.title() + " @ " + job.company(),
                            skills,
                            profile.seniority() == null ? "MID" : profile.seniority()))
                    .ifPresent(r -> {
                        QuestionEnrichment e = new QuestionEnrichment(
                                UUID.randomUUID(),
                                principal.getTenantId(),
                                q.getId(),
                                workspace.getId(),
                                r.confidence());
                        e.applyEnrichment(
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
                                null);
                        prepRepository.saveEnrichment(e);
                    });
        } catch (RuntimeException ignored) {
            // optional enrichment must not block mock create
        }
    }

    private PracticeCritiqueResult critiqueAnswer(
            UserPrincipal principal,
            InterviewPrepWorkspace workspace,
            InterviewQuestion question,
            MockQuestionItem item,
            String userAnswer) {
        final String modelBody;
        final String enriched;
        final QuestionCategory category;
        final Difficulty difficulty;
        if (question != null) {
            category = question.getCategory();
            difficulty = question.getDifficulty();
            modelBody = prepRepository
                    .findModelAnswerByQuestion(principal.getTenantId(), question.getId())
                    .map(ModelAnswer::getBody)
                    .orElse("");
            enriched = prepRepository
                    .findEnrichmentByQuestion(principal.getTenantId(), question.getId())
                    .map(QuestionEnrichment::getImprovedWording)
                    .orElse("");
        } else {
            category = QuestionCategory.ROLE;
            difficulty = Difficulty.MEDIUM;
            modelBody = "";
            enriched = "";
        }
        final String original = question != null ? question.getBody() : item.getQuestionSnapshot();
        final String answerText = userAnswer;
        ProfileSnapshot profile;
        JobSnapshot job;
        try {
            profile = profileQueryPort.getProfile(principal, workspace.getProfileId());
            job = jobQueryPort.findJob(principal.getTenantId(), workspace.getJobId()).orElse(null);
        } catch (RuntimeException e) {
            profile = null;
            job = null;
        }
        String profileSummary = profile == null
                ? ""
                : profile.displayName() + " | " + profile.headline() + " | " + profile.seniority();
        String jobSummary = job == null ? "" : job.title() + " @ " + job.company();
        String skills = profile == null || profile.skillNames() == null
                ? ""
                : String.join(", ", profile.skillNames());
        String experience = profile == null || profile.seniority() == null ? "MID" : profile.seniority();

        return interviewAIPort
                .critiquePracticeAnswer(new PracticeCritiqueCommand(
                        original,
                        enriched,
                        modelBody,
                        answerText,
                        category,
                        difficulty,
                        profileSummary,
                        jobSummary,
                        skills,
                        experience))
                .orElseGet(() -> heuristicCritique(answerText, modelBody));
    }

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
                "Heuristic mock critique (AI unavailable).",
                List.of("Answer recorded"),
                List.of("AI critique unavailable"),
                List.of(),
                List.of("Re-run complete when AI is available"),
                List.of("Review model answer for this topic"),
                ConfidenceLevel.LOW,
                "heuristic",
                "interview.intelligence.critique_answer",
                "heuristic-1.0.0",
                null,
                0);
    }

    private MockSessionSummaryDto buildSummary(
            MockInterviewSession session, List<MockQuestionItem> items, List<MockAnswer> answers) {
        Map<UUID, MockAnswer> byItem = answers.stream()
                .collect(Collectors.toMap(MockAnswer::getMockItemId, Function.identity(), (a, b) -> a));
        List<MockQuestionScoreDto> perQ = new ArrayList<>();
        Map<String, List<Double>> byCategory = new HashMap<>();
        double sum = 0;
        int scored = 0;
        for (MockQuestionItem item : items) {
            MockAnswer a = byItem.get(item.getId());
            Double score = a == null ? null : a.getScore();
            String cat = a != null && a.getCategory() != null
                    ? a.getCategory()
                    : "GENERAL";
            perQ.add(new MockQuestionScoreDto(
                    item.getId(),
                    item.getQuestionId(),
                    item.getOrdinal(),
                    cat,
                    score,
                    item.getQuestionSnapshot()));
            if (score != null) {
                sum += score;
                scored++;
                byCategory.computeIfAbsent(cat, k -> new ArrayList<>()).add(score);
            }
        }
        Double average = scored == 0 ? null : Math.round((sum / scored) * 10.0) / 10.0;
        List<Map.Entry<String, Double>> avgs = byCategory.entrySet().stream()
                .map(e -> Map.entry(
                        e.getKey(),
                        e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0)))
                .sorted(Comparator.comparingDouble(Map.Entry<String, Double>::getValue).reversed())
                .toList();
        List<String> strongest = avgs.stream().limit(3).map(Map.Entry::getKey).toList();
        List<String> weakest = avgs.stream()
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
        double completion = session.getQuestionCount() <= 0
                ? 0
                : Math.min(100.0, 100.0 * answers.size() / session.getQuestionCount());
        String summaryText = average == null
                ? "Mock interview incomplete or unscored."
                : "Mock interview " + session.getMode() + " finished with average score " + average
                        + " across " + scored + " answered question(s). Completion "
                        + Math.round(completion) + "%.";
        return new MockSessionSummaryDto(
                average,
                average,
                session.getQuestionCount() > 0 ? session.getQuestionCount() : items.size(),
                answers.size(),
                Math.round(completion * 10.0) / 10.0,
                session.getTotalTimeSec(),
                strongest,
                weakest,
                summaryText,
                perQ);
    }

    private Optional<MockSessionSummaryDto> readSummary(String json) {
        if (json == null || json.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new com.fasterxml.jackson.databind.ObjectMapper()
                    .findAndRegisterModules()
                    .readValue(json, MockSessionSummaryDto.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private MockSessionResponse loadResponse(UserPrincipal principal, MockInterviewSession session) {
        List<MockQuestionItem> items = mockRepository.listItems(principal.getTenantId(), session.getId());
        List<MockAnswer> answers = listAnswers(principal, session.getId());
        MockSessionSummaryDto summary = null;
        if (session.getSummaryJson() != null) {
            summary = readSummary(session.getSummaryJson()).orElse(null);
        }
        if (summary == null && (session.getStatus() == MockSessionStatus.COMPLETED || !answers.isEmpty())) {
            summary = buildSummary(session, items, answers);
        }
        return toResponse(session, items, answers, summary);
    }

    private MockSessionResponse toResponse(
            MockInterviewSession session,
            List<MockQuestionItem> items,
            List<MockAnswer> answers,
            MockSessionSummaryDto summary) {
        Map<UUID, MockAnswer> byItem = answers.stream()
                .collect(Collectors.toMap(MockAnswer::getMockItemId, Function.identity(), (a, b) -> a));
        Integer timeLimit = items.stream()
                .map(MockQuestionItem::getTimeLimitSec)
                .filter(t -> t != null)
                .findFirst()
                .orElse(null);
        List<MockQuestionItemDto> itemDtos = items.stream()
                .map(i -> {
                    MockAnswer a = byItem.get(i.getId());
                    return toItemDto(i, a != null, a == null ? null : a.getScore());
                })
                .toList();
        return new MockSessionResponse(
                session.getId(),
                session.getWorkspaceId(),
                session.getOwnerUserId(),
                session.getMode(),
                session.getStatus(),
                session.getOverallScore(),
                session.getCurrentOrdinal(),
                session.getQuestionCount(),
                session.getAnsweredCount(),
                session.completionPercent(),
                session.getTotalTimeSec(),
                timeLimit,
                session.getStartedAt(),
                session.getPausedAt(),
                session.getCompletedAt(),
                session.getCreatedAt(),
                session.getUpdatedAt(),
                itemDtos,
                summary);
    }

    private MockQuestionItemDto toItemDto(MockQuestionItem item, boolean answered, Double score) {
        return new MockQuestionItemDto(
                item.getId(),
                item.getQuestionId(),
                item.getOrdinal(),
                item.getQuestionSnapshot(),
                item.getTimeLimitSec(),
                answered,
                score);
    }

    private List<MockAnswer> listAnswers(UserPrincipal principal, UUID sessionId) {
        return mockRepository.listAnswers(principal.getTenantId(), sessionId);
    }

    private InterviewPrepWorkspace requireAccessiblePrep(UserPrincipal principal, UUID prepId) {
        InterviewPrepWorkspace workspace = prepRepository
                .findWorkspace(principal.getTenantId(), prepId)
                .orElseThrow(() -> ApiException.notFound("Interview prep workspace not found: " + prepId));
        if (!isElevated(principal) && !workspace.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's interview prep");
        }
        return workspace;
    }

    private MockInterviewSession requireAccessibleSession(UserPrincipal principal, UUID sessionId) {
        MockInterviewSession session = mockRepository
                .findSession(principal.getTenantId(), sessionId)
                .orElseThrow(() -> ApiException.notFound("Mock session not found: " + sessionId));
        if (!isElevated(principal) && !session.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's mock session");
        }
        return session;
    }

    private static boolean isElevated(UserPrincipal principal) {
        var roles = principal.getRoles();
        return roles.contains("ORG_OWNER")
                || roles.contains("ORG_ADMIN")
                || roles.contains("RECRUITER")
                || roles.contains("PLATFORM_ADMIN");
    }
}
