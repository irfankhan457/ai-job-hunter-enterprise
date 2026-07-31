package com.aijobhunter.interviewintelligence.application.port;

import com.aijobhunter.interviewintelligence.domain.model.ConfidenceLevel;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import java.util.List;
import java.util.Optional;

/**
 * Outbound AI port — implementations must use ai-platform only.
 */
public interface InterviewAIPort {

    Optional<QuestionEnrichmentResult> enrichQuestion(QuestionEnrichmentCommand command);

    Optional<ModelAnswerResult> generateModelAnswer(ModelAnswerCommand command);

    Optional<PracticeCritiqueResult> critiquePracticeAnswer(PracticeCritiqueCommand command);

    Optional<LearningPlanAssistResult> assistLearningPlan(LearningPlanAssistCommand command);

    record QuestionEnrichmentCommand(
            String originalQuestion,
            QuestionCategory category,
            Difficulty difficulty,
            String profileSummary,
            String jobSummary,
            String skills,
            String experience) {
    }

    record QuestionEnrichmentResult(
            String improvedWording,
            List<String> followUpQuestions,
            List<String> interviewHints,
            List<String> discussionTopics,
            String difficultyExplanation,
            String questionIntent,
            ConfidenceLevel confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
    }

    record ModelAnswerCommand(
            String originalQuestion,
            String enrichedWording,
            QuestionCategory category,
            Difficulty difficulty,
            String technology,
            String profileSummary,
            String jobSummary,
            String skills,
            String experience,
            String enrichmentHints) {
    }

    record ModelAnswerResult(
            String body,
            List<String> keyDiscussionPoints,
            List<String> importantConcepts,
            List<String> commonMistakes,
            List<String> followUpTopics,
            Integer suggestedDurationSec,
            ConfidenceLevel confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
    }

    record PracticeCritiqueCommand(
            String originalQuestion,
            String enrichedWording,
            String modelAnswer,
            String userAnswer,
            QuestionCategory category,
            Difficulty difficulty,
            String profileSummary,
            String jobSummary,
            String skills,
            String experience) {
    }

    record PracticeCritiqueResult(
            double overallScore,
            double technicalAccuracy,
            double completeness,
            double communicationQuality,
            String evaluationSummary,
            List<String> strengths,
            List<String> weaknesses,
            List<String> missingConcepts,
            List<String> improvementSuggestions,
            List<String> followUpPractice,
            ConfidenceLevel confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
    }

    record LearningPlanAssistCommand(
            String skillGapsSummary,
            String readinessBreakdown,
            String profileSummary,
            String jobSummary,
            String skills) {
    }

    record LearningPlanAssistResult(
            String roadmapSummary,
            List<String> priorityOrderHints,
            List<String> practiceRecommendations,
            String readinessExplanation,
            ConfidenceLevel confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed) {
    }
}
