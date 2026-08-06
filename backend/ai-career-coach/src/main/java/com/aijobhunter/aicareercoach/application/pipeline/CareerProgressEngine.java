package com.aijobhunter.aicareercoach.application.pipeline;

import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressSnapshot.CoachingTip;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewPrepSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerMilestone;
import com.aijobhunter.aicareercoach.domain.model.CareerProgress;
import com.aijobhunter.aicareercoach.domain.model.CareerRoadmap;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import com.aijobhunter.aicareercoach.domain.model.MilestoneStatus;
import com.aijobhunter.aicareercoach.domain.model.RoadmapStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Deterministic career progress tracking and continuous coaching advice.
 * Does not call AI providers; AI may enrich narratives only.
 */
@Component
public class CareerProgressEngine {

    public CareerProgressSnapshot evaluate(
            ProfileSnapshot profile,
            CandidateIntelligenceSnapshot candidate,
            List<InterviewPrepSnapshot> preps,
            Double averageReadiness,
            AnalyticsDashboardSnapshot analytics,
            List<CareerGoal> goals,
            List<CareerMilestone> milestones,
            List<CareerRoadmap> roadmaps,
            List<CareerProgress> history,
            List<String> targetRoles) {

        Map<String, Double> previous = latestMetrics(history);

        double goalCompletion = pct(
                goals == null
                        ? 0
                        : goals.stream().filter(g -> g.getStatus() == GoalStatus.ACHIEVED).count(),
                goals == null ? 0 : goals.size());
        double milestoneCompletion = pct(
                milestones == null
                        ? 0
                        : milestones.stream().filter(m -> m.getStatus() == MilestoneStatus.COMPLETED).count(),
                milestones == null ? 0 : milestones.size());
        long activeRoadmaps = roadmaps == null
                ? 0
                : roadmaps.stream()
                        .filter(r -> r.getStatus() == RoadmapStatus.ACTIVE || r.getStatus() == RoadmapStatus.GENERATED)
                        .count();
        double roadmapCompletion = activeRoadmaps == 0
                ? 0
                : milestoneCompletion; // roadmap progress tracked via its milestones

        double completionPercentage = weightedAverage(
                goalCompletion, 0.35, milestoneCompletion, 0.45, roadmapCompletion, 0.20);

        double interviewReadiness = averageReadiness == null ? 0 : clamp(averageReadiness);
        double prevReadiness = previous.getOrDefault(CareerProgressSnapshot.Metrics.INTERVIEW_READINESS, interviewReadiness);
        double interviewReadinessDelta = round(interviewReadiness - prevReadiness);

        int prepCount = preps == null ? 0 : preps.size();
        double practiceScoreTrend = computePracticeTrend(preps, previous);
        double mockInterviewTrend = computeMockTrend(prepCount, interviewReadiness, previous);

        double successRate = analytics == null ? 0 : clamp(analytics.successRate() * 100.0);
        double prevSuccess = previous.getOrDefault(
                CareerProgressSnapshot.Metrics.APPLICATION_SUCCESS_TREND, successRate);
        double applicationSuccessTrend = round(successRate - prevSuccess + successRate * 0.1);

        double recruiterSignal = analytics == null
                ? 0
                : clamp(analytics.offerRatio() * 100.0 * 0.5 + analytics.productivityScore() * 0.5);
        double prevRecruiter = previous.getOrDefault(
                CareerProgressSnapshot.Metrics.RECRUITER_ENGAGEMENT_TREND, recruiterSignal);
        double recruiterEngagementTrend = round(recruiterSignal - prevRecruiter + recruiterSignal * 0.05);

        double momentumScore = clamp(
                completionPercentage * 0.35
                        + interviewReadiness * 0.25
                        + Math.max(0, interviewReadinessDelta) * 2.0
                        + Math.max(0, mockInterviewTrend) * 0.15
                        + Math.max(0, applicationSuccessTrend) * 0.1
                        + Math.max(0, recruiterEngagementTrend) * 0.1);

        double consistencyScore = computeConsistency(
                goals, milestones, prepCount, analytics, previous, completionPercentage);

        double careerHealth = clamp(
                completionPercentage * 0.3
                        + interviewReadiness * 0.25
                        + consistencyScore * 0.2
                        + momentumScore * 0.15
                        + profileCompleteness(profile) * 0.1);

        double overallProgress = clamp(
                completionPercentage * 0.5 + careerHealth * 0.3 + momentumScore * 0.2);

        List<CoachingTip> tips = buildCoachingTips(
                profile,
                candidate,
                goals,
                milestones,
                roadmaps,
                targetRoles,
                interviewReadiness,
                interviewReadinessDelta,
                prepCount,
                analytics,
                goalCompletion,
                milestoneCompletion);

        String narrative = buildDeterministicNarrative(
                overallProgress, careerHealth, momentumScore, consistencyScore, tips);
        String motivation = String.format(
                Locale.ROOT,
                "You are at %.0f%% overall progress with a career health of %.0f. Keep the streak going.",
                overallProgress,
                careerHealth);
        String encouragement = momentumScore >= 55
                ? "Momentum is on your side — protect weekly focus blocks."
                : "Momentum can rebuild quickly with one completed milestone this week.";
        String explanation = String.format(
                Locale.ROOT,
                "Scores: completion=%.0f, readiness=%.0f (Δ%.1f), consistency=%.0f, momentum=%.0f.",
                completionPercentage,
                interviewReadiness,
                interviewReadinessDelta,
                consistencyScore,
                momentumScore);

        return new CareerProgressSnapshot(
                round(overallProgress),
                round(careerHealth),
                round(momentumScore),
                round(consistencyScore),
                round(completionPercentage),
                round(roadmapCompletion),
                round(milestoneCompletion),
                round(goalCompletion),
                round(interviewReadiness),
                interviewReadinessDelta,
                round(practiceScoreTrend),
                round(mockInterviewTrend),
                round(applicationSuccessTrend),
                round(recruiterEngagementTrend),
                tips,
                narrative,
                motivation,
                encouragement,
                explanation,
                "DETERMINISTIC",
                "none",
                null,
                null,
                null,
                0,
                Instant.now());
    }

    private List<CoachingTip> buildCoachingTips(
            ProfileSnapshot profile,
            CandidateIntelligenceSnapshot candidate,
            List<CareerGoal> goals,
            List<CareerMilestone> milestones,
            List<CareerRoadmap> roadmaps,
            List<String> targetRoles,
            double readiness,
            double readinessDelta,
            int prepCount,
            AnalyticsDashboardSnapshot analytics,
            double goalCompletion,
            double milestoneCompletion) {

        List<CoachingTip> tips = new ArrayList<>();
        String role = targetRoles != null && !targetRoles.isEmpty()
                ? targetRoles.get(0)
                : (candidate != null && candidate.primaryRole() != null ? candidate.primaryRole() : "your target role");

        boolean hasActiveRoadmap = roadmaps != null
                && roadmaps.stream()
                        .anyMatch(r -> r.getStatus() == RoadmapStatus.ACTIVE || r.getStatus() == RoadmapStatus.GENERATED);
        if (hasActiveRoadmap && milestoneCompletion < 100) {
            tips.add(new CoachingTip(
                    "CONTINUE_ROADMAP",
                    "Continue " + role + " roadmap — complete the next open milestone.",
                    "INFO",
                    "ROADMAP"));
        } else if (!hasActiveRoadmap) {
            tips.add(new CoachingTip(
                    "GENERATE_ROADMAP",
                    "Generate a multi-horizon roadmap to structure progress.",
                    "HIGH",
                    "ROADMAP"));
        }

        if (prepCount < 2 || readiness < 60) {
            tips.add(new CoachingTip(
                    "INCREASE_MOCKS",
                    "Increase mock interviews — aim for at least 2 practice sessions this week.",
                    "HIGH",
                    "INTERVIEW"));
        }
        if (readinessDelta > 0) {
            tips.add(new CoachingTip(
                    "READINESS_IMPROVING",
                    "Interview readiness improving — keep the current practice cadence.",
                    "INFO",
                    "INTERVIEW"));
        }

        if (profile == null
                || profile.headline() == null
                || profile.headline().isBlank()
                || profile.skills() == null
                || profile.skills().size() < 5) {
            tips.add(new CoachingTip(
                    "RESUME_NEEDS_IMPROVEMENT",
                    "Resume needs improvement — expand skills and tighten headline/summary.",
                    "HIGH",
                    "RESUME"));
        }

        if (analytics == null || analytics.activePipeline() < 3) {
            tips.add(new CoachingTip(
                    "APPLY_MORE",
                    "Apply to more companies — grow the high-fit application pipeline.",
                    "MEDIUM",
                    "APPLICATION"));
        }

        boolean networkingGoalOpen = goals != null
                && goals.stream()
                        .anyMatch(g -> g.getTitle() != null
                                && g.getTitle().toLowerCase(Locale.ROOT).contains("network")
                                && g.getStatus() != GoalStatus.ACHIEVED
                                && g.getStatus() != GoalStatus.DROPPED);
        if (networkingGoalOpen) {
            tips.add(new CoachingTip(
                    "NETWORKING_MISSED",
                    "Networking target missed — schedule 2 outreach conversations this week.",
                    "MEDIUM",
                    "NETWORKING"));
        }

        boolean portfolioIncomplete = goals != null
                && goals.stream()
                        .anyMatch(g -> g.getTitle() != null
                                && g.getTitle().toLowerCase(Locale.ROOT).contains("portfolio")
                                && g.getStatus() != GoalStatus.ACHIEVED);
        if (portfolioIncomplete || milestoneCompletion < 40) {
            tips.add(new CoachingTip(
                    "PORTFOLIO_INCOMPLETE",
                    "Portfolio incomplete — ship or update one public project artifact.",
                    "MEDIUM",
                    "PORTFOLIO"));
        }

        if (goalCompletion < 25 && goals != null && !goals.isEmpty()) {
            tips.add(new CoachingTip(
                    "GOAL_FOCUS",
                    "Focus on one measurable goal this sprint and mark progress weekly.",
                    "MEDIUM",
                    "GOAL"));
        }

        if (candidate != null && candidate.missingSkills() != null && !candidate.missingSkills().isEmpty()) {
            String skill = candidate.missingSkills().get(0);
            tips.add(new CoachingTip(
                    "SKILL_GAP",
                    "Continue skill work on " + skill + " to close the top gap for " + role + ".",
                    "HIGH",
                    "SKILL"));
        }

        if (tips.isEmpty()) {
            tips.add(new CoachingTip(
                    "STEADY_STATE",
                    "Progress is balanced — maintain weekly milestones, mocks, and applications.",
                    "INFO",
                    "GENERAL"));
        }
        return tips;
    }

    private String buildDeterministicNarrative(
            double overall, double health, double momentum, double consistency, List<CoachingTip> tips) {
        String top = tips.isEmpty() ? "stay consistent" : tips.get(0).message();
        return String.format(
                Locale.ROOT,
                "Career progress snapshot: overall %.0f%%, health %.0f, momentum %.0f, consistency %.0f. Priority: %s",
                overall,
                health,
                momentum,
                consistency,
                top);
    }

    private double computePracticeTrend(List<InterviewPrepSnapshot> preps, Map<String, Double> previous) {
        if (preps == null || preps.isEmpty()) {
            return previous.getOrDefault(CareerProgressSnapshot.Metrics.PRACTICE_SCORE_TREND, 0.0) - 5;
        }
        double avg = preps.stream().mapToDouble(InterviewPrepSnapshot::readinessScore).average().orElse(0);
        double prev = previous.getOrDefault(CareerProgressSnapshot.Metrics.PRACTICE_SCORE_TREND, avg);
        return round(avg - prev + avg * 0.05);
    }

    private double computeMockTrend(int prepCount, double readiness, Map<String, Double> previous) {
        double signal = Math.min(100, prepCount * 15.0 + readiness * 0.4);
        double prev = previous.getOrDefault(CareerProgressSnapshot.Metrics.MOCK_INTERVIEW_TREND, signal);
        return round(signal - prev + (prepCount > 0 ? 5 : -5));
    }

    private double computeConsistency(
            List<CareerGoal> goals,
            List<CareerMilestone> milestones,
            int prepCount,
            AnalyticsDashboardSnapshot analytics,
            Map<String, Double> previous,
            double completion) {
        double activity = 0;
        if (goals != null && goals.stream().anyMatch(g -> g.getStatus() == GoalStatus.IN_PROGRESS)) {
            activity += 20;
        }
        if (milestones != null
                && milestones.stream().anyMatch(m -> m.getStatus() == MilestoneStatus.IN_PROGRESS
                        || m.getStatus() == MilestoneStatus.COMPLETED)) {
            activity += 25;
        }
        if (prepCount > 0) {
            activity += Math.min(25, prepCount * 8);
        }
        if (analytics != null && analytics.activePipeline() > 0) {
            activity += Math.min(20, analytics.activePipeline() * 4);
        }
        activity += completion * 0.1;
        double prev = previous.getOrDefault(CareerProgressSnapshot.Metrics.CONSISTENCY, activity);
        // blend with previous for smoother consistency
        return clamp(activity * 0.7 + prev * 0.3);
    }

    private double profileCompleteness(ProfileSnapshot profile) {
        if (profile == null) {
            return 20;
        }
        double s = 40;
        if (profile.headline() != null && !profile.headline().isBlank()) {
            s += 15;
        }
        if (profile.skills() != null) {
            s += Math.min(30, profile.skills().size() * 4);
        }
        if (profile.yearsExperience() != null && profile.yearsExperience() > 0) {
            s += 15;
        }
        return clamp(s);
    }

    private Map<String, Double> latestMetrics(List<CareerProgress> history) {
        Map<String, Double> map = new HashMap<>();
        if (history == null || history.isEmpty()) {
            return map;
        }
        List<CareerProgress> sorted = history.stream()
                .sorted(Comparator.comparing(CareerProgress::getRecordedAt).reversed())
                .toList();
        for (CareerProgress p : sorted) {
            map.putIfAbsent(p.getMetricKey(), p.getMetricValue());
        }
        return map;
    }

    private static double pct(long done, long total) {
        if (total <= 0) {
            return 0;
        }
        return clamp(100.0 * done / total);
    }

    private static double weightedAverage(double a, double wa, double b, double wb, double c, double wc) {
        return clamp(a * wa + b * wb + c * wc);
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(100, v));
    }

    private static double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
