package com.aijobhunter.aicareercoach.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewPrepSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerHorizon;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CareerCoachingEngineTest {

    CareerCoachingEngine engine;
    UUID tenantId;
    UUID workspaceId;

    @BeforeEach
    void setUp() {
        engine = new CareerCoachingEngine();
        tenantId = UUID.randomUUID();
        workspaceId = UUID.randomUUID();
    }

    @Test
    void deterministicModeProducesFullStructureWithoutAi() {
        ProfileSnapshot profile =
                new ProfileSnapshot(UUID.randomUUID(), "Alex", "Backend Engineer", 6, List.of("Java", "Spring"));
        CandidateIntelligenceSnapshot ci = new CandidateIntelligenceSnapshot(
                UUID.randomUUID(),
                profile.id(),
                "BACKEND",
                "SENIOR",
                78.0,
                List.of("kubernetes"),
                List.of("Strong Java backend"));
        CareerGoal goal = new CareerGoal(UUID.randomUUID(), tenantId, workspaceId, "Become Staff");
        goal.update(null, null, "Staff Engineer", null, null, GoalStatus.OPEN, null);

        CareerCoachingResult result = engine.analyze(
                profile,
                ci,
                List.of(new InterviewPrepSnapshot(UUID.randomUUID(), profile.id(), null, 55.0, "ACTIVE")),
                55.0,
                new AnalyticsDashboardSnapshot(4, 0.15, 0.05, 50.0),
                List.of(goal),
                List.of("Staff Engineer"),
                CareerHorizon.ONE_YEAR);

        assertEquals("DETERMINISTIC", result.mode());
        assertEquals("none", result.providerId());
        assertFalse(result.summary().isBlank());
        assertFalse(result.strengths().isEmpty());
        assertTrue(result.skillGaps().stream().anyMatch(g -> g.skill().equals("kubernetes")));
        assertFalse(result.recommendations().isEmpty());
        assertFalse(result.nextActions().isEmpty());
        assertFalse(result.shortTermGoals().isEmpty() && result.longTermGoals().isEmpty());
        assertTrue(result.confidence() > 0.5);
    }

    @Test
    void worksWithMinimalSignals() {
        CareerCoachingResult result =
                engine.analyze(null, null, List.of(), 0.0, null, List.of(), List.of(), CareerHorizon.OPEN);

        assertEquals("DETERMINISTIC", result.mode());
        assertFalse(result.weaknesses().isEmpty());
        assertFalse(result.recommendations().isEmpty());
        assertFalse(result.nextActions().isEmpty());
    }

    @Test
    void doesNotMutateProfileSnapshot() {
        List<String> skills = List.of("Java");
        ProfileSnapshot profile = new ProfileSnapshot(UUID.randomUUID(), "Alex", "Eng", 3, skills);
        engine.analyze(profile, null, List.of(), null, null, List.of(), List.of(), CareerHorizon.SIX_MONTHS);
        assertEquals(1, profile.skills().size());
        assertEquals("Java", profile.skills().get(0));
        assertEquals("Alex", profile.displayName());
    }
}
