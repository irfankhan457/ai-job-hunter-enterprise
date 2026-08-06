package com.aijobhunter.aicareercoach.application.pipeline;

import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult.NextActionSeed;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult.RecommendationSeed;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult.SkillGap;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewPrepSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerHorizon;
import com.aijobhunter.aicareercoach.domain.model.GoalPriority;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import com.aijobhunter.aicareercoach.domain.model.RecommendationCategory;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Deterministic AI Career Coaching engine.
 * Produces a full coaching analysis without calling AI providers.
 * AI may enrich explanation/summary later via {@link com.aijobhunter.aicareercoach.application.port.acl.CareerCoachAIPort}.
 */
@Component
public class CareerCoachingEngine {

    public CareerCoachingResult analyze(
            ProfileSnapshot profile,
            CandidateIntelligenceSnapshot candidate,
            List<InterviewPrepSnapshot> interviewPreps,
            Double averageInterviewReadiness,
            AnalyticsDashboardSnapshot analytics,
            List<CareerGoal> goals,
            List<String> targetRoles,
            CareerHorizon horizon) {

        List<String> strengths = new ArrayList<>();
        List<String> weaknesses = new ArrayList<>();
        List<SkillGap> skillGaps = new ArrayList<>();
        List<RecommendationSeed> recommendations = new ArrayList<>();
        List<NextActionSeed> nextActions = new ArrayList<>();
        List<String> shortTermGoals = new ArrayList<>();
        List<String> longTermGoals = new ArrayList<>();

        analyzeProfile(profile, strengths, weaknesses, nextActions);
        analyzeCandidateIntelligence(candidate, strengths, weaknesses, skillGaps, recommendations, nextActions);
        analyzeInterviewReadiness(
                interviewPreps, averageInterviewReadiness, strengths, weaknesses, recommendations, nextActions);
        analyzeAnalytics(analytics, strengths, weaknesses, recommendations, nextActions);
        analyzeGoals(goals, targetRoles, horizon, shortTermGoals, longTermGoals, recommendations, nextActions);

        if (strengths.isEmpty()) {
            strengths.add("Committed to structured career growth via coaching workspace");
        }
        if (weaknesses.isEmpty() && skillGaps.isEmpty()) {
            weaknesses.add("Limited external signal data — complete profile and interview prep for richer coaching");
        }

        double confidence = computeConfidence(profile, candidate, averageInterviewReadiness, analytics, goals);
        String summary = buildSummary(
                profile, candidate, targetRoles, horizon, strengths.size(), skillGaps.size(), confidence);

        return new CareerCoachingResult(
                summary,
                strengths,
                weaknesses,
                skillGaps,
                recommendations,
                nextActions,
                shortTermGoals,
                longTermGoals,
                confidence,
                Instant.now(),
                "DETERMINISTIC",
                null,
                "none",
                null,
                null,
                null,
                0);
    }

    private void analyzeProfile(
            ProfileSnapshot profile,
            List<String> strengths,
            List<String> weaknesses,
            List<NextActionSeed> nextActions) {
        if (profile == null) {
            weaknesses.add("No profile linked — coaching is less personalized");
            nextActions.add(new NextActionSeed(
                    "Link or complete your candidate profile",
                    "Connect a Profile Intelligence profile so coaching can use skills and experience.",
                    GoalPriority.HIGH,
                    nextActions.size() + 1));
            return;
        }
        if (profile.displayName() != null && !profile.displayName().isBlank()) {
            strengths.add("Profile identity established (" + profile.displayName() + ")");
        }
        if (profile.yearsExperience() != null && profile.yearsExperience() >= 5) {
            strengths.add("Solid experience base (" + profile.yearsExperience() + " years)");
        } else if (profile.yearsExperience() == null || profile.yearsExperience() < 2) {
            weaknesses.add("Limited years of experience on profile — emphasize projects and outcomes");
        }
        List<String> skills = profile.skills() == null ? List.of() : profile.skills();
        if (skills.size() >= 5) {
            strengths.add("Diverse skill inventory (" + skills.size() + " skills listed)");
        } else if (skills.isEmpty()) {
            weaknesses.add("No skills listed on profile");
            nextActions.add(new NextActionSeed(
                    "Add core skills to your profile",
                    "List 8–12 role-relevant skills to unlock gap analysis.",
                    GoalPriority.HIGH,
                    nextActions.size() + 1));
        } else {
            weaknesses.add("Sparse skill list (" + skills.size() + ") — expand for better targeting");
        }
        if (profile.headline() == null || profile.headline().isBlank()) {
            weaknesses.add("Missing professional headline");
            nextActions.add(new NextActionSeed(
                    "Write a concise professional headline",
                    "Summarize target role and primary stack in one line.",
                    GoalPriority.MEDIUM,
                    nextActions.size() + 1));
        } else {
            strengths.add("Clear professional headline: " + truncate(profile.headline(), 80));
        }
    }

    private void analyzeCandidateIntelligence(
            CandidateIntelligenceSnapshot candidate,
            List<String> strengths,
            List<String> weaknesses,
            List<SkillGap> skillGaps,
            List<RecommendationSeed> recommendations,
            List<NextActionSeed> nextActions) {
        if (candidate == null) {
            weaknesses.add("No Candidate Intelligence analysis available");
            recommendations.add(new RecommendationSeed(
                    RecommendationCategory.OTHER,
                    "Run Candidate Intelligence analysis",
                    "Generate a candidate intelligence report to ground coaching in skills, role, and seniority signals.",
                    GoalPriority.HIGH,
                    0.85));
            nextActions.add(new NextActionSeed(
                    "Analyze your profile with Candidate Intelligence",
                    "Open Candidate Intelligence and run analysis on your linked profile.",
                    GoalPriority.HIGH,
                    nextActions.size() + 1));
            return;
        }
        if (candidate.primaryRole() != null) {
            strengths.add("Identified primary role: " + candidate.primaryRole());
        }
        if (candidate.seniority() != null) {
            strengths.add("Seniority band: " + candidate.seniority());
        }
        if (candidate.careerStrengthScore() >= 70) {
            strengths.add(String.format(
                    Locale.ROOT, "Strong career strength score (%.0f)", candidate.careerStrengthScore()));
        } else if (candidate.careerStrengthScore() < 50) {
            weaknesses.add(String.format(
                    Locale.ROOT,
                    "Career strength score is low (%.0f) — focus on profile quality and role fit",
                    candidate.careerStrengthScore()));
        }
        if (candidate.strengths() != null) {
            for (String s : candidate.strengths()) {
                if (s != null && !s.isBlank() && !strengths.contains(s)) {
                    strengths.add(s);
                }
            }
        }
        if (candidate.missingSkills() != null) {
            for (String skill : candidate.missingSkills()) {
                if (skill == null || skill.isBlank()) {
                    continue;
                }
                skillGaps.add(new SkillGap(skill, "Missing expected skill for role family", "HIGH"));
                recommendations.add(new RecommendationSeed(
                        RecommendationCategory.SKILL,
                        "Close skill gap: " + skill,
                        "Build demonstrable experience with " + skill + " via project or certification.",
                        GoalPriority.HIGH,
                        0.8));
                nextActions.add(new NextActionSeed(
                        "Practice or learn " + skill,
                        "Schedule deliberate practice and capture evidence on profile/projects.",
                        GoalPriority.HIGH,
                        nextActions.size() + 1));
            }
        }
    }

    private void analyzeInterviewReadiness(
            List<InterviewPrepSnapshot> preps,
            Double averageReadiness,
            List<String> strengths,
            List<String> weaknesses,
            List<RecommendationSeed> recommendations,
            List<NextActionSeed> nextActions) {
        double readiness = averageReadiness == null ? 0 : averageReadiness;
        int prepCount = preps == null ? 0 : preps.size();
        if (prepCount == 0) {
            weaknesses.add("No interview prep workspaces found");
            recommendations.add(new RecommendationSeed(
                    RecommendationCategory.INTERVIEW,
                    "Start interview preparation",
                    "Create an Interview Intelligence prep workspace for a target role or job.",
                    GoalPriority.HIGH,
                    0.82));
            nextActions.add(new NextActionSeed(
                    "Create an interview prep workspace",
                    "Use Interview Intelligence to practice role-specific questions.",
                    GoalPriority.HIGH,
                    nextActions.size() + 1));
            return;
        }
        if (readiness >= 70) {
            strengths.add(String.format(Locale.ROOT, "Interview readiness average is healthy (%.0f)", readiness));
        } else if (readiness >= 40) {
            weaknesses.add(String.format(
                    Locale.ROOT, "Interview readiness is moderate (%.0f) — increase practice cadence", readiness));
            recommendations.add(new RecommendationSeed(
                    RecommendationCategory.INTERVIEW,
                    "Increase mock interview practice",
                    "Run additional mock sessions focusing on weakest question categories.",
                    GoalPriority.MEDIUM,
                    0.75));
        } else {
            weaknesses.add(String.format(
                    Locale.ROOT, "Interview readiness is low (%.0f) — prioritize structured prep", readiness));
            recommendations.add(new RecommendationSeed(
                    RecommendationCategory.INTERVIEW,
                    "Intensive interview readiness plan",
                    "Schedule frequent practice and review model answers for core competencies.",
                    GoalPriority.CRITICAL,
                    0.88));
            nextActions.add(new NextActionSeed(
                    "Complete a mock interview this week",
                    "Practice and review critique feedback in Interview Intelligence.",
                    GoalPriority.CRITICAL,
                    nextActions.size() + 1));
        }
    }

    private void analyzeAnalytics(
            AnalyticsDashboardSnapshot analytics,
            List<String> strengths,
            List<String> weaknesses,
            List<RecommendationSeed> recommendations,
            List<NextActionSeed> nextActions) {
        if (analytics == null) {
            return;
        }
        if (analytics.productivityScore() >= 60) {
            strengths.add(String.format(
                    Locale.ROOT, "Healthy job-search productivity (%.0f)", analytics.productivityScore()));
        } else if (analytics.productivityScore() > 0 && analytics.productivityScore() < 40) {
            weaknesses.add("Job-search productivity is below target");
            recommendations.add(new RecommendationSeed(
                    RecommendationCategory.APPLICATION,
                    "Improve weekly application throughput",
                    "Set a consistent weekly application target and track completion.",
                    GoalPriority.MEDIUM,
                    0.7));
            nextActions.add(new NextActionSeed(
                    "Apply to 5 targeted roles this week",
                    "Focus on roles matching target titles and skill profile.",
                    GoalPriority.MEDIUM,
                    nextActions.size() + 1));
        }
        if (analytics.successRate() < 0.1 && analytics.activePipeline() > 3) {
            weaknesses.add("Low success rate relative to active pipeline");
            recommendations.add(new RecommendationSeed(
                    RecommendationCategory.APPLICATION,
                    "Tighten role targeting",
                    "Reduce spray-and-pray applications; prioritize high-fit postings.",
                    GoalPriority.HIGH,
                    0.72));
        }
        if (analytics.activePipeline() == 0) {
            weaknesses.add("Empty application pipeline");
            nextActions.add(new NextActionSeed(
                    "Build an active application pipeline",
                    "Add and track applications for priority roles.",
                    GoalPriority.MEDIUM,
                    nextActions.size() + 1));
        }
    }

    private void analyzeGoals(
            List<CareerGoal> goals,
            List<String> targetRoles,
            CareerHorizon horizon,
            List<String> shortTermGoals,
            List<String> longTermGoals,
            List<RecommendationSeed> recommendations,
            List<NextActionSeed> nextActions) {
        List<CareerGoal> openGoals = goals == null
                ? List.of()
                : goals.stream()
                        .filter(g -> g.getStatus() == GoalStatus.OPEN || g.getStatus() == GoalStatus.IN_PROGRESS)
                        .toList();

        if (openGoals.isEmpty()) {
            shortTermGoals.add("Define one measurable short-term career goal for the next 90 days");
            longTermGoals.add("Define a 12–24 month target role or level outcome");
            recommendations.add(new RecommendationSeed(
                    RecommendationCategory.CAREER_MOVE,
                    "Set explicit career goals",
                    "Add short- and long-term goals so coaching can prioritize milestones.",
                    GoalPriority.HIGH,
                    0.9));
            nextActions.add(new NextActionSeed(
                    "Add a 90-day career goal",
                    "Include success criteria and a target role.",
                    GoalPriority.HIGH,
                    nextActions.size() + 1));
        } else {
            for (CareerGoal g : openGoals) {
                boolean shortHorizon = g.getTargetDate() != null
                        && g.getTargetDate().isBefore(java.time.LocalDate.now().plusMonths(6));
                String line = g.getTitle()
                        + (g.getTargetRole() == null || g.getTargetRole().isBlank()
                                ? ""
                                : " → " + g.getTargetRole());
                if (shortHorizon || horizon == CareerHorizon.THREE_MONTHS || horizon == CareerHorizon.SIX_MONTHS) {
                    shortTermGoals.add(line);
                } else {
                    longTermGoals.add(line);
                }
            }
        }

        if (targetRoles != null && !targetRoles.isEmpty()) {
            String primary = targetRoles.get(0);
            if (shortTermGoals.stream().noneMatch(s -> s.toLowerCase(Locale.ROOT).contains(primary.toLowerCase(Locale.ROOT)))) {
                shortTermGoals.add("Align weekly work with target role: " + primary);
            }
            if (longTermGoals.isEmpty()) {
                longTermGoals.add("Land or grow into: " + primary);
            }
            recommendations.add(new RecommendationSeed(
                    RecommendationCategory.CAREER_MOVE,
                    "Validate fit for " + primary,
                    "Map required skills and interview themes for " + primary + " and close top gaps first.",
                    GoalPriority.MEDIUM,
                    0.78));
        }

        if (horizon == CareerHorizon.ONE_YEAR || horizon == CareerHorizon.TWO_YEARS || horizon == CareerHorizon.FIVE_YEARS) {
            if (longTermGoals.isEmpty()) {
                longTermGoals.add("Execute multi-horizon plan toward " + horizon.name().toLowerCase(Locale.ROOT).replace('_', ' '));
            }
        } else if (horizon == CareerHorizon.THREE_MONTHS || horizon == CareerHorizon.SIX_MONTHS) {
            if (shortTermGoals.isEmpty()) {
                shortTermGoals.add("Deliver visible progress within " + horizon.name().toLowerCase(Locale.ROOT).replace('_', ' '));
            }
        }

        // de-dupe next actions by title
        Set<String> seen = new LinkedHashSet<>();
        nextActions.removeIf(a -> !seen.add(a.title().toLowerCase(Locale.ROOT)));
    }

    private double computeConfidence(
            ProfileSnapshot profile,
            CandidateIntelligenceSnapshot candidate,
            Double readiness,
            AnalyticsDashboardSnapshot analytics,
            List<CareerGoal> goals) {
        double c = 0.35;
        if (profile != null) {
            c += 0.15;
            if (profile.skills() != null && !profile.skills().isEmpty()) {
                c += 0.05;
            }
        }
        if (candidate != null) {
            c += 0.2;
        }
        if (readiness != null && readiness > 0) {
            c += 0.1;
        }
        if (analytics != null) {
            c += 0.05;
        }
        if (goals != null && !goals.isEmpty()) {
            c += 0.1;
        }
        return Math.round(Math.min(0.95, c) * 1000.0) / 1000.0;
    }

    private String buildSummary(
            ProfileSnapshot profile,
            CandidateIntelligenceSnapshot candidate,
            List<String> targetRoles,
            CareerHorizon horizon,
            int strengthCount,
            int gapCount,
            double confidence) {
        String name = profile == null || profile.displayName() == null || profile.displayName().isBlank()
                ? "Candidate"
                : profile.displayName();
        String role = candidate != null && candidate.primaryRole() != null
                ? candidate.primaryRole()
                : (targetRoles != null && !targetRoles.isEmpty() ? targetRoles.get(0) : "generalist");
        String horizonLabel = horizon == null ? "open" : horizon.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return String.format(
                Locale.ROOT,
                "%s career coaching snapshot for %s (horizon: %s): %d strengths, %d skill gaps, confidence %.0f%%. Deterministic plan ready; AI may enrich narrative only.",
                name,
                role,
                horizonLabel,
                strengthCount,
                gapCount,
                confidence * 100);
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
