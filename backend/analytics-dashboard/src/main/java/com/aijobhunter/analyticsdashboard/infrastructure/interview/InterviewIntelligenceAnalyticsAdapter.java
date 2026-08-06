package com.aijobhunter.analyticsdashboard.infrastructure.interview;

import com.aijobhunter.analyticsdashboard.application.port.InterviewAnalyticsPort;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.application.service.LearningIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.application.service.MockInterviewApplicationService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component("analyticsDashboardInterviewAnalyticsAdapter")
public class InterviewIntelligenceAnalyticsAdapter implements InterviewAnalyticsPort {

    private final InterviewIntelligenceApplicationService interviewService;
    private final LearningIntelligenceApplicationService learningService;
    private final MockInterviewApplicationService mockService;

    public InterviewIntelligenceAnalyticsAdapter(
            InterviewIntelligenceApplicationService interviewService,
            LearningIntelligenceApplicationService learningService,
            MockInterviewApplicationService mockService) {
        this.interviewService = interviewService;
        this.learningService = learningService;
        this.mockService = mockService;
    }

    @Override
    public List<PrepSummary> listPreps(UserPrincipal principal) {
        return interviewService.listPrep(principal).stream()
                .map(p -> new PrepSummary(p.id(), p.profileId(), p.readinessScore(), p.updatedAt()))
                .toList();
    }

    @Override
    public ProgressPoint progress(UserPrincipal principal, UUID prepId) {
        var p = interviewService.progress(principal, prepId);
        return new ProgressPoint(
                prepId,
                p.readinessScore(),
                p.questionCount(),
                p.preparedQuestionCount(),
                p.learningItemCount(),
                p.learningItemsDone(),
                p.mockSessionCount(),
                p.mocksCompleted());
    }

    @Override
    public List<PracticePoint> listPractices(UserPrincipal principal, UUID prepId) {
        return interviewService.listPracticeEvaluations(principal, prepId).stream()
                .map(e -> new PracticePoint(
                        prepId, e.id(), e.overallScore(), e.evaluatedAt() != null ? e.evaluatedAt() : e.createdAt()))
                .toList();
    }

    @Override
    public List<MockPoint> listMyMocks(UserPrincipal principal) {
        return mockService.historyMine(principal).stream()
                .map(m -> new MockPoint(
                        m.id(),
                        m.prepId(),
                        m.status() == null ? null : m.status().name(),
                        m.overallScore(),
                        m.completedAt() != null ? m.completedAt() : m.updatedAt()))
                .toList();
    }

    @Override
    public LearningPoint learningProgress(UserPrincipal principal, UUID prepId) {
        var p = learningService.progress(principal, prepId);
        return new LearningPoint(
                prepId,
                p.readinessScore(),
                p.learningItemCount(),
                p.learningDoneCount(),
                p.learningCompletionPct());
    }
}
