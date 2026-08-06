package com.aijobhunter.aicareercoach.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewPrepSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CareerGoalEngineTest {

    CareerGoalEngine engine;

    @BeforeEach
    void setUp() {
        engine = new CareerGoalEngine();
    }

    @Test
    void generatesCoreGoalCategories() {
        ProfileSnapshot profile =
                new ProfileSnapshot(UUID.randomUUID(), "Alex", "Engineer", 6, List.of("Java"));
        CandidateIntelligenceSnapshot ci = new CandidateIntelligenceSnapshot(
                UUID.randomUUID(),
                profile.id(),
                "BACKEND",
                "SENIOR",
                70,
                List.of("kubernetes"),
                List.of());
        List<CareerGoalSeed> seeds = engine.generate(
                profile,
                ci,
                List.of(),
                40.0,
                new AnalyticsDashboardSnapshot(1, 0.05, 0.01, 30),
                4,
                List.of("Staff Engineer"),
                List.of());

        Set<String> categories = seeds.stream().map(CareerGoalSeed::category).collect(Collectors.toSet());
        assertTrue(categories.contains("SKILL_IMPROVEMENT"));
        assertTrue(categories.contains("INTERVIEW_READINESS"));
        assertTrue(categories.contains("PORTFOLIO_PROJECTS"));
        assertTrue(categories.contains("CERTIFICATION"));
        assertTrue(categories.contains("NETWORKING"));
        assertTrue(categories.contains("LEADERSHIP"));
        assertTrue(categories.contains("SALARY_TARGET"));
        assertFalse(seeds.isEmpty());
        assertTrue(seeds.stream().allMatch(s -> s.successCriteria() != null && !s.successCriteria().isEmpty()));
    }

    @Test
    void skipsDuplicateExistingTitles() {
        UUID tenant = UUID.randomUUID();
        UUID ws = UUID.randomUUID();
        CareerGoal existing = new CareerGoal(UUID.randomUUID(), tenant, ws, "Ship portfolio project for BACKEND");
        existing.update(null, "x", "BACKEND", null, null, GoalStatus.OPEN, null);

        ProfileSnapshot profile = new ProfileSnapshot(UUID.randomUUID(), "Alex", "Eng", 5, List.of("Java"));
        CandidateIntelligenceSnapshot ci = new CandidateIntelligenceSnapshot(
                UUID.randomUUID(), profile.id(), "BACKEND", "MID", 60, List.of(), List.of());

        List<CareerGoalSeed> seeds = engine.generate(
                profile,
                ci,
                List.of(new InterviewPrepSnapshot(UUID.randomUUID(), profile.id(), null, 75, "READY")),
                75.0,
                null,
                0,
                List.of("BACKEND"),
                List.of(existing));

        assertTrue(seeds.stream().noneMatch(s -> s.title().equalsIgnoreCase(existing.getTitle())));
    }

    @Test
    void doesNotMutateProfileSnapshot() {
        ProfileSnapshot profile =
                new ProfileSnapshot(UUID.randomUUID(), "Alex", "Eng", 3, List.of("Java"));
        engine.generate(profile, null, List.of(), 0.0, null, 0, List.of(), List.of());
        assertEqualsProfileUnchanged(profile);
    }

    private static void assertEqualsProfileUnchanged(ProfileSnapshot profile) {
        assertTrue(profile.displayName().equals("Alex"));
        assertTrue(profile.skills().size() == 1);
    }
}
