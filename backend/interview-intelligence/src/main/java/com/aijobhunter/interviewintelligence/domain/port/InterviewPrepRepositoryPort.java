package com.aijobhunter.interviewintelligence.domain.port;

import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import com.aijobhunter.interviewintelligence.domain.model.LearningProgressEvent;
import com.aijobhunter.interviewintelligence.domain.model.ModelAnswer;
import com.aijobhunter.interviewintelligence.domain.model.PracticeAnswer;
import com.aijobhunter.interviewintelligence.domain.model.QuestionEnrichment;
import com.aijobhunter.interviewintelligence.domain.model.ReadinessSnapshot;
import com.aijobhunter.interviewintelligence.domain.model.WeaknessItem;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistence port for interview prep workspace and child entities.
 */
public interface InterviewPrepRepositoryPort {

    InterviewPrepWorkspace saveWorkspace(InterviewPrepWorkspace workspace);

    Optional<InterviewPrepWorkspace> findWorkspace(UUID tenantId, UUID workspaceId);

    Optional<InterviewPrepWorkspace> findActiveByProfileAndJob(UUID tenantId, UUID profileId, UUID jobId);

    List<InterviewPrepWorkspace> listByOwner(UUID tenantId, UUID ownerUserId);

    /** Active (non-archived) workspaces updated since the given instant (for maintenance jobs). */
    List<InterviewPrepWorkspace> findActiveWorkspacesUpdatedSince(Instant since, int limit);

    InterviewQuestion saveQuestion(InterviewQuestion question);

    List<InterviewQuestion> saveQuestions(Collection<InterviewQuestion> questions);

    List<InterviewQuestion> listQuestions(UUID tenantId, UUID workspaceId);

    Optional<InterviewQuestion> findQuestion(UUID tenantId, UUID questionId);

    ModelAnswer saveModelAnswer(ModelAnswer answer);

    Optional<ModelAnswer> findModelAnswerByQuestion(UUID tenantId, UUID questionId);

    List<ModelAnswer> listModelAnswersForQuestions(UUID tenantId, Collection<UUID> questionIds);

    PracticeAnswer savePracticeAnswer(PracticeAnswer answer);

    Optional<PracticeAnswer> findPracticeAnswer(UUID tenantId, UUID practiceId);

    List<PracticeAnswer> listPracticeAnswersByWorkspace(UUID tenantId, UUID workspaceId);

    List<PracticeAnswer> listPracticeAnswersByQuestion(UUID tenantId, UUID questionId);

    List<PracticeAnswer> listPracticeAnswersByQuestionAndAuthor(
            UUID tenantId, UUID questionId, UUID authorUserId);

    WeaknessItem saveWeakness(WeaknessItem item);

    List<WeaknessItem> listWeaknesses(UUID tenantId, UUID workspaceId);

    List<WeaknessItem> saveWeaknesses(Collection<WeaknessItem> items);

    LearningPlanItem saveLearningItem(LearningPlanItem item);

    List<LearningPlanItem> saveLearningItems(Collection<LearningPlanItem> items);

    List<LearningPlanItem> listLearningItems(UUID tenantId, UUID workspaceId);

    Optional<LearningPlanItem> findLearningItem(UUID tenantId, UUID itemId);

    ReadinessSnapshot saveReadinessSnapshot(ReadinessSnapshot snapshot);

    Optional<ReadinessSnapshot> findLatestReadinessSnapshot(UUID tenantId, UUID workspaceId);

    List<ReadinessSnapshot> listReadinessSnapshots(UUID tenantId, UUID workspaceId);

    LearningProgressEvent saveLearningProgress(LearningProgressEvent event);

    List<LearningProgressEvent> listLearningProgress(UUID tenantId, UUID workspaceId);

    QuestionEnrichment saveEnrichment(QuestionEnrichment enrichment);

    Optional<QuestionEnrichment> findEnrichmentByQuestion(UUID tenantId, UUID questionId);

    List<QuestionEnrichment> listEnrichments(UUID tenantId, UUID workspaceId);
}
