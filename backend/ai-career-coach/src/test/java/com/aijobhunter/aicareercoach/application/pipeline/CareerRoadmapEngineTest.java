package com.aijobhunter.aicareercoach.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerHorizon;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CareerRoadmapEngineTest {

    CareerRoadmapEngine engine;

    @BeforeEach
    void setUp() {
        engine = new CareerRoadmapEngine();
    }

    @Test
    void generatesFourHorizonsDeterministically() {
        ProfileSnapshot profile =
                new ProfileSnapshot(UUID.randomUUID(), "Alex", "Engineer", 6, List.of("Java", "Spring"));
        CandidateIntelligenceSnapshot ci = new CandidateIntelligenceSnapshot(
                UUID.randomUUID(),
                profile.id(),
                "BACKEND",
                "SENIOR",
                75,
                List.of("kubernetes", "system design"),
                List.of("Java"));
        CareerGoal goal = new CareerGoal(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "Staff path");
        goal.update(null, null, "Staff Engineer", null, null, null, null);

        CareerRoadmapPlan plan = engine.generate(
                profile,
                ci,
                55.0,
                new AnalyticsDashboardSnapshot(3, 0.1, 0.05, 40),
                List.of(goal),
                List.of("Staff Engineer"),
                CareerHorizon.ONE_YEAR,
                5);

        assertEquals("DETERMINISTIC", plan.mode());
        assertEquals(4, plan.horizons().size());
        assertEquals(RoadmapHorizon.THIRTY_DAYS, plan.horizons().get(0).horizon());
        assertEquals(RoadmapHorizon.NINETY_DAYS, plan.horizons().get(1).horizon());
        assertEquals(RoadmapHorizon.SIX_MONTHS, plan.horizons().get(2).horizon());
        assertEquals(RoadmapHorizon.TWELVE_MONTHS, plan.horizons().get(3).horizon());
        for (var h : plan.horizons()) {
            assertFalse(h.milestones().isEmpty());
            assertFalse(h.learningObjectives().isEmpty());
            assertFalse(h.interviewObjectives().isEmpty());
            assertFalse(h.projectObjectives().isEmpty());
            assertFalse(h.successCriteria().isEmpty());
            assertTrue(h.estimatedEffortHours() > 0);
        }
        assertFalse(plan.sequencingExplanation().isBlank());
        assertFalse(plan.motivation().isBlank());
    }

    @Test
    void worksWithMinimalSignals() {
        CareerRoadmapPlan plan =
                engine.generate(null, null, null, null, List.of(), List.of(), CareerHorizon.OPEN, 0);
        assertEquals(4, plan.horizons().size());
        assertEquals("DETERMINISTIC", plan.mode());
    }

    @Test
    void doesNotMutateProfile() {
        List<String> skills = List.of("Java");
        ProfileSnapshot profile = new ProfileSnapshot(UUID.randomUUID(), "Alex", "Eng", 4, skills);
        engine.generate(profile, null, 40.0, null, List.of(), List.of("Backend"), CareerHorizon.SIX_MONTHS, 0);
        assertEquals(1, profile.skills().size());
        assertEquals("Alex", profile.displayName());
    }
}
