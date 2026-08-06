package com.aijobhunter.aicareercoach.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CareerProgressEngineTest {

    CareerProgressEngine engine;
    UUID tenantId;
    UUID workspaceId;

    @BeforeEach
    void setUp() {
        engine = new CareerProgressEngine();
        tenantId = UUID.randomUUID();
        workspaceId = UUID.randomUUID();
    }

    @Test
    void computesDeterministicScoresAndTips() {
        ProfileSnapshot profile =
                new ProfileSnapshot(UUID.randomUUID(), "Alex", "Engineer", 6, List.of("Java", "Spring"));
        CandidateIntelligenceSnapshot ci = new CandidateIntelligenceSnapshot(
                UUID.randomUUID(), profile.id(), "BACKEND", "SENIOR", 70, List.of("kubernetes"), List.of());
        CareerGoal open = new CareerGoal(UUID.randomUUID(), tenantId, workspaceId, "Improve skill: kubernetes");
        open.update(null, null, "Staff", null, null, GoalStatus.OPEN, null);
        CareerGoal done = new CareerGoal(UUID.randomUUID(), tenantId, workspaceId, "Done");
        done.update(null, null, null, null, null, GoalStatus.ACHIEVED, null);

        CareerRoadmap roadmap = new CareerRoadmap(UUID.randomUUID(), tenantId, workspaceId, "30-Day", 1);
        roadmap.markGenerated("sum", "none", null, null);
        roadmap.activate();

        CareerMilestone m1 = new CareerMilestone(UUID.randomUUID(), tenantId, roadmap.getId(), workspaceId, "M1", 1);
        m1.complete();
        CareerMilestone m2 = new CareerMilestone(UUID.randomUUID(), tenantId, roadmap.getId(), workspaceId, "M2", 2);

        CareerProgress prevReadiness = new CareerProgress(
                UUID.randomUUID(),
                tenantId,
                workspaceId,
                CareerProgressSnapshot.Metrics.INTERVIEW_READINESS,
                40,
                "%",
                Instant.now().minusSeconds(86400));

        CareerProgressSnapshot snap = engine.evaluate(
                profile,
                ci,
                List.of(new InterviewPrepSnapshot(UUID.randomUUID(), profile.id(), null, 55, "ACTIVE")),
                55.0,
                new AnalyticsDashboardSnapshot(2, 0.08, 0.02, 35),
                List.of(open, done),
                List.of(m1, m2),
                List.of(roadmap),
                List.of(prevReadiness),
                List.of("Staff Engineer"));

        assertEquals("DETERMINISTIC", snap.mode());
        assertTrue(snap.overallProgress() >= 0 && snap.overallProgress() <= 100);
        assertTrue(snap.careerHealth() >= 0 && snap.careerHealth() <= 100);
        assertTrue(snap.momentumScore() >= 0);
        assertTrue(snap.consistencyScore() >= 0);
        assertEquals(50.0, snap.goalCompletion(), 0.01);
        assertEquals(50.0, snap.milestoneCompletion(), 0.01);
        assertEquals(15.0, snap.interviewReadinessDelta(), 0.01);
        assertFalse(snap.coachingTips().isEmpty());
        assertTrue(snap.coachingTips().stream().anyMatch(t -> t.code().equals("INCREASE_MOCKS")
                || t.code().equals("CONTINUE_ROADMAP")
                || t.code().equals("SKILL_GAP")
                || t.code().equals("APPLY_MORE")));
        assertFalse(snap.narrative().isBlank());
    }

    @Test
    void generatesTrendsFromHistory() {
        CareerProgress prev = new CareerProgress(
                UUID.randomUUID(),
                tenantId,
                workspaceId,
                CareerProgressSnapshot.Metrics.INTERVIEW_READINESS,
                70,
                "%",
                Instant.now().minusSeconds(3600));
        CareerProgressSnapshot snap = engine.evaluate(
                null,
                null,
                List.of(new InterviewPrepSnapshot(UUID.randomUUID(), null, null, 80, "READY")),
                80.0,
                new AnalyticsDashboardSnapshot(5, 0.2, 0.1, 60),
                List.of(),
                List.of(),
                List.of(),
                List.of(prev),
                List.of());
        assertEquals(10.0, snap.interviewReadinessDelta(), 0.01);
        assertTrue(snap.practiceScoreTrend() != 0 || snap.mockInterviewTrend() != 0);
    }

    @Test
    void doesNotMutateProfile() {
        List<String> skills = List.of("Java");
        ProfileSnapshot profile = new ProfileSnapshot(UUID.randomUUID(), "Alex", "Eng", 4, skills);
        engine.evaluate(profile, null, List.of(), 30.0, null, List.of(), List.of(), List.of(), List.of(), List.of());
        assertEquals(1, profile.skills().size());
        assertEquals("Alex", profile.displayName());
    }
}
