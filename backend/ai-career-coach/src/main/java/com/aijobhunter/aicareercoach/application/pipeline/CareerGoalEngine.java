package com.aijobhunter.aicareercoach.application.pipeline;

import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewPrepSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.GoalPriority;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Deterministic career goal generator grounded in ACL snapshots.
 * Does not call AI providers.
 */
@Component
public class CareerGoalEngine {

    public List<CareerGoalSeed> generate(
            ProfileSnapshot profile,
            CandidateIntelligenceSnapshot candidate,
            List<InterviewPrepSnapshot> preps,
            Double averageReadiness,
            AnalyticsDashboardSnapshot analytics,
            long activeJobs,
            List<String> targetRoles,
            List<CareerGoal> existingGoals) {

        Set<String> existingTitles = new LinkedHashSet<>();
        if (existingGoals != null) {
            for (CareerGoal g : existingGoals) {
                if (g.getStatus() != GoalStatus.DROPPED && g.getTitle() != null) {
                    existingTitles.add(g.getTitle().toLowerCase(Locale.ROOT));
                }
            }
        }

        String role = targetRoles != null && !targetRoles.isEmpty()
                ? targetRoles.get(0)
                : (candidate != null && candidate.primaryRole() != null
                        ? candidate.primaryRole()
                        : "target role");

        List<CareerGoalSeed> seeds = new ArrayList<>();
        LocalDate now = LocalDate.now();

        // Skill Improvement
        if (candidate != null && candidate.missingSkills() != null && !candidate.missingSkills().isEmpty()) {
            String skill = candidate.missingSkills().get(0);
            seeds.add(new CareerGoalSeed(
                    "SKILL_IMPROVEMENT",
                    "Improve skill: " + skill,
                    "Close the " + skill + " gap identified by Candidate Intelligence for " + role + ".",
                    role,
                    now.plusMonths(3),
                    GoalPriority.HIGH,
                    List.of("Complete structured learning path for " + skill, "Demo project using " + skill)));
        } else if (profile != null && (profile.skills() == null || profile.skills().size() < 5)) {
            seeds.add(new CareerGoalSeed(
                    "SKILL_IMPROVEMENT",
                    "Expand core skill inventory",
                    "Document and practice 8–12 role-relevant skills on profile.",
                    role,
                    now.plusMonths(2),
                    GoalPriority.HIGH,
                    List.of("Profile lists >= 8 skills", "Weekly practice log")));
        }

        // Interview Readiness
        double readiness = averageReadiness == null ? 0 : averageReadiness;
        int prepCount = preps == null ? 0 : preps.size();
        if (prepCount == 0 || readiness < 70) {
            seeds.add(new CareerGoalSeed(
                    "INTERVIEW_READINESS",
                    "Raise interview readiness to 70+",
                    "Use Interview Intelligence mocks and critique loops until average readiness is sustainable.",
                    role,
                    now.plusMonths(2),
                    GoalPriority.CRITICAL,
                    List.of("Average readiness >= 70", "At least 4 mock sessions completed")));
        }

        // Resume Improvement
        if (profile == null
                || profile.headline() == null
                || profile.headline().isBlank()
                || profile.yearsExperience() == null) {
            seeds.add(new CareerGoalSeed(
                    "RESUME_IMPROVEMENT",
                    "Strengthen resume / profile narrative",
                    "Tighten headline, summary, and quantified impact bullets aligned to " + role + ".",
                    role,
                    now.plusMonths(1),
                    GoalPriority.HIGH,
                    List.of("Headline and summary updated", "3 quantified impact bullets")));
        }

        // Portfolio Projects
        seeds.add(new CareerGoalSeed(
                "PORTFOLIO_PROJECTS",
                "Ship portfolio project for " + role,
                "Deliver a public project demonstrating stack depth and problem ownership.",
                role,
                now.plusMonths(4),
                GoalPriority.MEDIUM,
                List.of("Public repo + README", "Demo video or live URL")));

        // Certification
        if (candidate != null
                && candidate.missingSkills() != null
                && candidate.missingSkills().stream()
                        .anyMatch(s -> s != null
                                && (s.toLowerCase(Locale.ROOT).contains("aws")
                                        || s.toLowerCase(Locale.ROOT).contains("kubernetes")
                                        || s.toLowerCase(Locale.ROOT).contains("security")))) {
            seeds.add(new CareerGoalSeed(
                    "CERTIFICATION",
                    "Earn a market-relevant certification",
                    "Complete a certification that validates a top skill gap for " + role + ".",
                    role,
                    now.plusMonths(6),
                    GoalPriority.MEDIUM,
                    List.of("Exam scheduled", "Practice exams passed at target score")));
        } else {
            seeds.add(new CareerGoalSeed(
                    "CERTIFICATION",
                    "Evaluate certification ROI",
                    "Decide whether a certification accelerates " + role + " outcomes; if yes, schedule it.",
                    role,
                    now.plusMonths(3),
                    GoalPriority.LOW,
                    List.of("Written go/no-go decision", "If go: study plan started")));
        }

        // Networking
        seeds.add(new CareerGoalSeed(
                "NETWORKING",
                "Build professional network for " + role,
                "Conduct structured outreach and informational conversations in the target domain.",
                role,
                now.plusMonths(3),
                GoalPriority.MEDIUM,
                List.of("8 meaningful conversations", "2 referrals or intros")));

        // Leadership
        if (candidate != null
                && candidate.seniority() != null
                && List.of("SENIOR", "LEAD", "PRINCIPAL", "STAFF")
                        .contains(candidate.seniority().toUpperCase(Locale.ROOT))) {
            seeds.add(new CareerGoalSeed(
                    "LEADERSHIP",
                    "Demonstrate leadership scope",
                    "Lead a cross-functional initiative or mentorship program with measurable outcomes.",
                    role,
                    now.plusMonths(6),
                    GoalPriority.HIGH,
                    List.of("Initiative charter written", "Outcome metrics reported")));
        } else {
            seeds.add(new CareerGoalSeed(
                    "LEADERSHIP",
                    "Build leadership foundations",
                    "Practice technical mentoring and clear written communication.",
                    role,
                    now.plusMonths(4),
                    GoalPriority.MEDIUM,
                    List.of("Mentor 1 peer or junior", "Publish 1 technical write-up")));
        }

        // Salary Target
        seeds.add(new CareerGoalSeed(
                "SALARY_TARGET",
                "Define and pursue compensation target",
                "Research market bands for " + role + " and align negotiation evidence pack.",
                role,
                now.plusMonths(9),
                GoalPriority.MEDIUM,
                List.of("Target band documented", "Negotiation talking points ready")));

        // Analytics-driven application goal
        if (analytics != null && (analytics.activePipeline() < 3 || analytics.successRate() < 0.1)) {
            seeds.add(new CareerGoalSeed(
                    "APPLICATION_PIPELINE",
                    "Improve application pipeline health",
                    "Increase high-fit applications and conversion using Analytics Dashboard signals.",
                    role,
                    now.plusMonths(2),
                    GoalPriority.HIGH,
                    List.of("Active pipeline >= 5", "Weekly application cadence met")));
        } else if (activeJobs > 0) {
            seeds.add(new CareerGoalSeed(
                    "APPLICATION_PIPELINE",
                    "Target active opportunities",
                    "Review active job postings (" + activeJobs + " in tenant) and apply to high-fit roles.",
                    role,
                    now.plusMonths(1),
                    GoalPriority.MEDIUM,
                    List.of("3 tailored applications submitted")));
        }

        List<CareerGoalSeed> filtered = new ArrayList<>();
        for (CareerGoalSeed seed : seeds) {
            if (!existingTitles.contains(seed.title().toLowerCase(Locale.ROOT))) {
                filtered.add(seed);
            }
        }
        return filtered;
    }
}
