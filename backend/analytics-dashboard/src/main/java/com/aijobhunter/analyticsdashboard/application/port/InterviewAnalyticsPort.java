package com.aijobhunter.analyticsdashboard.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface InterviewAnalyticsPort {

    record PrepSummary(UUID prepId, UUID profileId, double readinessScore, Instant updatedAt) {
    }

    record ProgressPoint(
            UUID prepId,
            double readinessScore,
            int questionCount,
            int preparedCount,
            int learningItemCount,
            int learningDone,
            int mockSessionCount,
            int mocksCompleted) {
    }

    record PracticePoint(UUID prepId, UUID practiceId, Double overallScore, Instant evaluatedAt) {
    }

    record MockPoint(
            UUID sessionId, UUID prepId, String status, Double overallScore, Instant completedAt) {
    }

    record LearningPoint(
            UUID prepId,
            double readinessScore,
            int learningItemCount,
            int learningDoneCount,
            double learningCompletionPct) {
    }

    List<PrepSummary> listPreps(UserPrincipal principal);

    ProgressPoint progress(UserPrincipal principal, UUID prepId);

    List<PracticePoint> listPractices(UserPrincipal principal, UUID prepId);

    List<MockPoint> listMyMocks(UserPrincipal principal);

    LearningPoint learningProgress(UserPrincipal principal, UUID prepId);
}
