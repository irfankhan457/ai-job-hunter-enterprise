package com.aijobhunter.aicareercoach.application.pipeline;

import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapPlan.HorizonPlan;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapPlan.MilestoneSeed;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerHorizon;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Deterministic multi-horizon career roadmap generator.
 * Does not call AI providers; AI may enrich narratives later.
 */
@Component
public class CareerRoadmapEngine {

    public CareerRoadmapPlan generate(
            ProfileSnapshot profile,
            CandidateIntelligenceSnapshot candidate,
            Double interviewReadiness,
            AnalyticsDashboardSnapshot analytics,
            List<CareerGoal> goals,
            List<String> targetRoles,
            CareerHorizon workspaceHorizon,
            long activeJobs) {

        String role = resolveTargetRole(candidate, targetRoles, goals);
        List<String> gaps = candidate != null && candidate.missingSkills() != null
                ? candidate.missingSkills()
                : List.of();
        String primaryGap = gaps.isEmpty() ? "core system design" : gaps.get(0);
        String skillFocus = profile != null && profile.skills() != null && !profile.skills().isEmpty()
                ? profile.skills().get(0)
                : "Java";

        List<HorizonPlan> horizons = new ArrayList<>();
        horizons.add(buildThirtyDay(role, primaryGap, skillFocus, interviewReadiness));
        horizons.add(buildNinetyDay(role, gaps, skillFocus, interviewReadiness, analytics));
        horizons.add(buildSixMonth(role, gaps, activeJobs, analytics));
        horizons.add(buildTwelveMonth(role, workspaceHorizon, candidate));

        String sequencing = String.format(
                Locale.ROOT,
                "Sequence: stabilize foundations in 30 days (%s), deepen role fit by day 90, expand impact by 6 months, and target %s outcomes by 12 months. Do not skip interview practice while building projects.",
                primaryGap,
                role);

        String motivation = String.format(
                Locale.ROOT,
                "Stay consistent: small weekly wins compound toward %s. Measure progress via completed milestones, mock interviews, and shipped projects.",
                role);

        return new CareerRoadmapPlan(
                horizons,
                sequencing,
                motivation,
                "DETERMINISTIC",
                "none",
                null,
                null,
                null,
                0,
                Instant.now());
    }

    private HorizonPlan buildThirtyDay(
            String role, String primaryGap, String skillFocus, Double readiness) {
        List<MilestoneSeed> milestones = List.of(
                seed("Baseline skills audit", "Document current skills vs " + role + " expectations; prioritize "
                        + primaryGap + ".", 1, 7, 6, "LEARNING"),
                seed(
                        "Close top skill gap: " + primaryGap,
                        "Complete a focused learning sprint on " + primaryGap + " with notes and demos.",
                        2,
                        14,
                        12,
                        "LEARNING"),
                seed(
                        "Interview warm-up",
                        readiness != null && readiness < 50
                                ? "Daily 30-minute interview drills; focus on fundamentals."
                                : "2–3 mock sessions covering behavioral + technical basics.",
                        3,
                        21,
                        8,
                        "INTERVIEW"),
                seed(
                        "Ship a micro-project",
                        "Build a small portfolio piece using " + skillFocus + " that demonstrates " + primaryGap + ".",
                        4,
                        30,
                        16,
                        "PROJECT"));

        return new HorizonPlan(
                RoadmapHorizon.THIRTY_DAYS,
                RoadmapHorizon.THIRTY_DAYS.displayTitle() + " — " + role,
                "30-day foundation plan for " + role + " focusing on " + primaryGap + " and interview rhythm.",
                milestones,
                List.of("Master fundamentals of " + primaryGap, "Daily deliberate practice log"),
                List.of("Complete 2 mock interviews", "Refresh STAR stories for recent work"),
                List.of("Publish micro-project README with architecture notes"),
                List.of(),
                List.of(
                        "Skill gap learning notes completed",
                        "2 mock interviews done",
                        "1 micro-project shipped"),
                milestones.stream().mapToInt(MilestoneSeed::estHours).sum());
    }

    private HorizonPlan buildNinetyDay(
            String role,
            List<String> gaps,
            String skillFocus,
            Double readiness,
            AnalyticsDashboardSnapshot analytics) {
        String gap2 = gaps.size() > 1 ? gaps.get(1) : "cloud deployment";
        List<MilestoneSeed> milestones = List.of(
                seed(
                        "Structured learning path",
                        "Complete intermediate modules covering " + String.join(", ", gaps.isEmpty() ? List.of("system design") : gaps.stream().limit(3).toList()) + ".",
                        1,
                        45,
                        24,
                        "LEARNING"),
                seed(
                        "Interview readiness sprint",
                        readiness != null && readiness >= 70
                                ? "Maintain readiness with weekly mocks; expand to system design."
                                : "Raise readiness with bi-weekly mocks and critique review.",
                        2,
                        60,
                        18,
                        "INTERVIEW"),
                seed(
                        "Portfolio project v1",
                        "Ship a production-shaped project using " + skillFocus + " + " + gap2 + ".",
                        3,
                        75,
                        30,
                        "PROJECT"),
                seed(
                        "Application targeting",
                        analytics != null && analytics.activePipeline() == 0
                                ? "Open a pipeline of 8–12 high-fit applications."
                                : "Improve conversion with tighter targeting and tailored resumes.",
                        4,
                        90,
                        12,
                        "OTHER"));

        return new HorizonPlan(
                RoadmapHorizon.NINETY_DAYS,
                RoadmapHorizon.NINETY_DAYS.displayTitle() + " — " + role,
                "90-day depth plan: skill stack, interview readiness, and portfolio proof for " + role + ".",
                milestones,
                List.of("Complete intermediate path for top gaps", "Weekly learning review"),
                List.of("6+ mock interviews logged", "System design case study practiced"),
                List.of("Portfolio project v1 live with demo"),
                List.of("Consider role-relevant associate certification if gap is cloud/security"),
                List.of(
                        "Interview readiness score trend upward",
                        "Portfolio project public",
                        "Active application pipeline > 5"),
                milestones.stream().mapToInt(MilestoneSeed::estHours).sum());
    }

    private HorizonPlan buildSixMonth(
            String role, List<String> gaps, long activeJobs, AnalyticsDashboardSnapshot analytics) {
        List<MilestoneSeed> milestones = List.of(
                seed(
                        "Advanced specialization",
                        "Deepen specialization aligned to " + role + " (focus: "
                                + (gaps.isEmpty() ? "architecture" : gaps.get(0))
                                + ").",
                        1,
                        120,
                        40,
                        "LEARNING"),
                seed(
                        "Certification track",
                        "Complete or schedule a market-recognized certification supporting " + role + ".",
                        2,
                        140,
                        30,
                        "CERTIFICATION"),
                seed(
                        "Capstone project",
                        "Deliver a capstone that proves end-to-end ownership (design → ship → metrics).",
                        3,
                        160,
                        50,
                        "PROJECT"),
                seed(
                        "Interview excellence",
                        "Run full-loop mock interviews; refine leadership and conflict stories.",
                        4,
                        180,
                        20,
                        "INTERVIEW"));

        String pipelineNote = activeJobs > 0
                ? "Leverage " + activeJobs + " active tenant jobs for practice targeting."
                : "Expand job search sources and network referrals.";

        return new HorizonPlan(
                RoadmapHorizon.SIX_MONTHS,
                RoadmapHorizon.SIX_MONTHS.displayTitle() + " — " + role,
                "6-month impact plan for " + role + ". " + pipelineNote,
                milestones,
                List.of("Advanced curriculum complete", "Teach-back notes for peers"),
                List.of("Full-loop mock interviews monthly", "Leadership behavioral bank ready"),
                List.of("Capstone with measurable outcomes"),
                List.of("Primary certification attempt scheduled or completed"),
                List.of(
                        "Certification progress documented",
                        "Capstone demo complete",
                        analytics != null && analytics.successRate() < 0.1
                                ? "Application success rate improved"
                                : "Stable application success rate"),
                milestones.stream().mapToInt(MilestoneSeed::estHours).sum());
    }

    private HorizonPlan buildTwelveMonth(String role, CareerHorizon workspaceHorizon, CandidateIntelligenceSnapshot ci) {
        String seniority = ci != null && ci.seniority() != null ? ci.seniority() : "next level";
        List<MilestoneSeed> milestones = List.of(
                seed(
                        "Leadership / scope expansion",
                        "Own a cross-team initiative or open-source contribution visible at " + seniority + " scope.",
                        1,
                        240,
                        40,
                        "OTHER"),
                seed(
                        "Market positioning",
                        "Refresh narrative for " + role + "; publish 2 technical write-ups; expand network.",
                        2,
                        280,
                        24,
                        "OTHER"),
                seed(
                        "Offer-ready interview mastery",
                        "Sustain high readiness; practice negotiation and leveling conversations.",
                        3,
                        320,
                        20,
                        "INTERVIEW"),
                seed(
                        "Role transition or promotion case",
                        "Assemble evidence pack for promotion or external " + role + " offers.",
                        4,
                        365,
                        30,
                        "OTHER"));

        String horizonNote = workspaceHorizon == null
                ? "open horizon"
                : workspaceHorizon.name().toLowerCase(Locale.ROOT).replace('_', ' ');

        return new HorizonPlan(
                RoadmapHorizon.TWELVE_MONTHS,
                RoadmapHorizon.TWELVE_MONTHS.displayTitle() + " — " + role,
                "12-month trajectory toward " + role + " (" + horizonNote + "), with leadership and market proof.",
                milestones,
                List.of("Mentorship or tech talk delivered", "Advanced specialty retained"),
                List.of("Quarterly full-loop mock reviews", "Negotiation prep complete"),
                List.of("Signature project / open-source impact"),
                List.of("Advanced certification if still open"),
                List.of(
                        "Promotion/offer package ready",
                        "Public professional brand assets live",
                        "Sustained interview readiness"),
                milestones.stream().mapToInt(MilestoneSeed::estHours).sum());
    }

    private static MilestoneSeed seed(
            String title, String description, int ordinal, int days, int hours, String category) {
        return new MilestoneSeed(title, description, ordinal, days, hours, category);
    }

    private static String resolveTargetRole(
            CandidateIntelligenceSnapshot candidate, List<String> targetRoles, List<CareerGoal> goals) {
        if (targetRoles != null && !targetRoles.isEmpty() && targetRoles.get(0) != null && !targetRoles.get(0).isBlank()) {
            return targetRoles.get(0);
        }
        if (goals != null) {
            for (CareerGoal g : goals) {
                if (g.getTargetRole() != null && !g.getTargetRole().isBlank()) {
                    return g.getTargetRole();
                }
            }
        }
        if (candidate != null && candidate.primaryRole() != null && !candidate.primaryRole().isBlank()) {
            return candidate.primaryRole();
        }
        return "Target Role";
    }
}
