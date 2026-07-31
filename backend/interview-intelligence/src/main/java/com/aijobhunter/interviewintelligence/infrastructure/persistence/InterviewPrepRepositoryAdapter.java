package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import com.aijobhunter.interviewintelligence.domain.model.LearningProgressEvent;
import com.aijobhunter.interviewintelligence.domain.model.ModelAnswer;
import com.aijobhunter.interviewintelligence.domain.model.PracticeAnswer;
import com.aijobhunter.interviewintelligence.domain.model.PrepWorkspaceStatus;
import com.aijobhunter.interviewintelligence.domain.model.QuestionEnrichment;
import com.aijobhunter.interviewintelligence.domain.model.ReadinessSnapshot;
import com.aijobhunter.interviewintelligence.domain.model.WeaknessItem;
import com.aijobhunter.interviewintelligence.domain.port.InterviewPrepRepositoryPort;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class InterviewPrepRepositoryAdapter implements InterviewPrepRepositoryPort {

    private final SpringDataInterviewPrepWorkspaceRepository workspaces;
    private final SpringDataInterviewQuestionRepository questions;
    private final SpringDataModelAnswerRepository modelAnswers;
    private final SpringDataPracticeAnswerRepository practiceAnswers;
    private final SpringDataWeaknessItemRepository weaknesses;
    private final SpringDataLearningPlanItemRepository learningItems;
    private final SpringDataQuestionEnrichmentRepository enrichments;
    private final SpringDataReadinessSnapshotRepository readinessSnapshots;
    private final SpringDataLearningProgressEventRepository learningProgress;

    public InterviewPrepRepositoryAdapter(
            SpringDataInterviewPrepWorkspaceRepository workspaces,
            SpringDataInterviewQuestionRepository questions,
            SpringDataModelAnswerRepository modelAnswers,
            SpringDataPracticeAnswerRepository practiceAnswers,
            SpringDataWeaknessItemRepository weaknesses,
            SpringDataLearningPlanItemRepository learningItems,
            SpringDataQuestionEnrichmentRepository enrichments,
            SpringDataReadinessSnapshotRepository readinessSnapshots,
            SpringDataLearningProgressEventRepository learningProgress) {
        this.workspaces = workspaces;
        this.questions = questions;
        this.modelAnswers = modelAnswers;
        this.practiceAnswers = practiceAnswers;
        this.weaknesses = weaknesses;
        this.learningItems = learningItems;
        this.enrichments = enrichments;
        this.readinessSnapshots = readinessSnapshots;
        this.learningProgress = learningProgress;
    }

    @Override
    public InterviewPrepWorkspace saveWorkspace(InterviewPrepWorkspace workspace) {
        return workspaces.save(workspace);
    }

    @Override
    public Optional<InterviewPrepWorkspace> findWorkspace(UUID tenantId, UUID workspaceId) {
        return workspaces.findByIdAndTenantIdAndDeletedAtIsNull(workspaceId, tenantId);
    }

    @Override
    public Optional<InterviewPrepWorkspace> findActiveByProfileAndJob(
            UUID tenantId, UUID profileId, UUID jobId) {
        return workspaces
                .findFirstByTenantIdAndProfileIdAndJobIdAndDeletedAtIsNullAndStatusNotOrderByUpdatedAtDesc(
                        tenantId, profileId, jobId, PrepWorkspaceStatus.ARCHIVED);
    }

    @Override
    public List<InterviewPrepWorkspace> listByOwner(UUID tenantId, UUID ownerUserId) {
        return workspaces.findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
                tenantId, ownerUserId);
    }

    @Override
    public List<InterviewPrepWorkspace> findActiveWorkspacesUpdatedSince(Instant since, int limit) {
        return workspaces.findActiveUpdatedSince(since, PageRequest.of(0, Math.max(1, limit)));
    }

    @Override
    public InterviewQuestion saveQuestion(InterviewQuestion question) {
        return questions.save(question);
    }

    @Override
    public List<InterviewQuestion> saveQuestions(Collection<InterviewQuestion> questionList) {
        if (questionList == null || questionList.isEmpty()) {
            return List.of();
        }
        return questions.saveAll(questionList);
    }

    @Override
    public List<InterviewQuestion> listQuestions(UUID tenantId, UUID workspaceId) {
        return questions.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByRankOrderAsc(
                tenantId, workspaceId);
    }

    @Override
    public Optional<InterviewQuestion> findQuestion(UUID tenantId, UUID questionId) {
        return questions.findByIdAndTenantIdAndDeletedAtIsNull(questionId, tenantId);
    }

    @Override
    public ModelAnswer saveModelAnswer(ModelAnswer answer) {
        return modelAnswers.save(answer);
    }

    @Override
    public Optional<ModelAnswer> findModelAnswerByQuestion(UUID tenantId, UUID questionId) {
        return modelAnswers.findByTenantIdAndQuestionIdAndDeletedAtIsNull(tenantId, questionId);
    }

    @Override
    public List<ModelAnswer> listModelAnswersForQuestions(UUID tenantId, Collection<UUID> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return List.of();
        }
        return modelAnswers.findByTenantIdAndQuestionIdInAndDeletedAtIsNull(tenantId, questionIds);
    }

    @Override
    public PracticeAnswer savePracticeAnswer(PracticeAnswer answer) {
        return practiceAnswers.save(answer);
    }

    @Override
    public Optional<PracticeAnswer> findPracticeAnswer(UUID tenantId, UUID practiceId) {
        return practiceAnswers.findByIdAndTenantIdAndDeletedAtIsNull(practiceId, tenantId);
    }

    @Override
    public List<PracticeAnswer> listPracticeAnswersByWorkspace(UUID tenantId, UUID workspaceId) {
        return practiceAnswers.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public List<PracticeAnswer> listPracticeAnswersByQuestion(UUID tenantId, UUID questionId) {
        return practiceAnswers.findByTenantIdAndQuestionIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, questionId);
    }

    @Override
    public List<PracticeAnswer> listPracticeAnswersByQuestionAndAuthor(
            UUID tenantId, UUID questionId, UUID authorUserId) {
        return practiceAnswers
                .findByTenantIdAndQuestionIdAndAuthorUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                        tenantId, questionId, authorUserId);
    }

    @Override
    public WeaknessItem saveWeakness(WeaknessItem item) {
        return weaknesses.save(item);
    }

    @Override
    public List<WeaknessItem> listWeaknesses(UUID tenantId, UUID workspaceId) {
        return weaknesses.findByTenantIdAndWorkspaceIdAndDeletedAtIsNull(tenantId, workspaceId);
    }

    @Override
    public List<WeaknessItem> saveWeaknesses(Collection<WeaknessItem> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return weaknesses.saveAll(items);
    }

    @Override
    public LearningPlanItem saveLearningItem(LearningPlanItem item) {
        return learningItems.save(item);
    }

    @Override
    public List<LearningPlanItem> saveLearningItems(Collection<LearningPlanItem> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return learningItems.saveAll(items);
    }

    @Override
    public List<LearningPlanItem> listLearningItems(UUID tenantId, UUID workspaceId) {
        return learningItems.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByPriorityAsc(
                tenantId, workspaceId);
    }

    @Override
    public Optional<LearningPlanItem> findLearningItem(UUID tenantId, UUID itemId) {
        return learningItems.findByIdAndTenantIdAndDeletedAtIsNull(itemId, tenantId);
    }

    @Override
    public ReadinessSnapshot saveReadinessSnapshot(ReadinessSnapshot snapshot) {
        return readinessSnapshots.save(snapshot);
    }

    @Override
    public Optional<ReadinessSnapshot> findLatestReadinessSnapshot(UUID tenantId, UUID workspaceId) {
        return readinessSnapshots.findFirstByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByGeneratedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public List<ReadinessSnapshot> listReadinessSnapshots(UUID tenantId, UUID workspaceId) {
        return readinessSnapshots.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByGeneratedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public LearningProgressEvent saveLearningProgress(LearningProgressEvent event) {
        return learningProgress.save(event);
    }

    @Override
    public List<LearningProgressEvent> listLearningProgress(UUID tenantId, UUID workspaceId) {
        return learningProgress.findByTenantIdAndWorkspaceIdOrderByCreatedAtDesc(tenantId, workspaceId);
    }

    @Override
    public QuestionEnrichment saveEnrichment(QuestionEnrichment enrichment) {
        return enrichments.save(enrichment);
    }

    @Override
    public Optional<QuestionEnrichment> findEnrichmentByQuestion(UUID tenantId, UUID questionId) {
        return enrichments.findByTenantIdAndQuestionIdAndDeletedAtIsNull(tenantId, questionId);
    }

    @Override
    public List<QuestionEnrichment> listEnrichments(UUID tenantId, UUID workspaceId) {
        return enrichments.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByGeneratedAtDesc(
                tenantId, workspaceId);
    }
}
