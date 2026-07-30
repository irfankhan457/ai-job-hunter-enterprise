package com.aijobhunter.matching.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.common.port.JobQueryPort.JobSnapshot;
import com.aijobhunter.common.port.ProfileQueryPort.ProfileSnapshot;
import com.aijobhunter.matching.domain.MatchScoreBreakdown;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JobMatchScorerTest {

    private final JobMatchScorer scorer = new JobMatchScorer();

    @Test
    void highOverlapProducesHighScore() {
        UUID tenantId = UUID.randomUUID();
        ProfileSnapshot profile = profile(
                tenantId,
                "Senior Java Engineer",
                "REMOTE",
                "SENIOR",
                140000,
                List.of("Java", "Spring Boot", "PostgreSQL"));
        JobSnapshot job = job(
                tenantId,
                "Senior Java Engineer",
                true,
                "SENIOR",
                140000,
                180000,
                "Build APIs with Java Spring Boot and PostgreSQL",
                "Java, Spring Boot, PostgreSQL");

        MatchScoreBreakdown score = scorer.score(profile, job);
        assertTrue(score.total() >= 70.0, "expected high match, got " + score.total());
    }

    @Test
    void remoteMismatchLowersLocationScore() {
        UUID tenantId = UUID.randomUUID();
        ProfileSnapshot remoteOnly = profile(tenantId, "Engineer", "REMOTE", "MID", null, List.of("Java"));
        JobSnapshot onsite = job(tenantId, "Engineer", false, "MID", null, null, "Java role", "Java");
        MatchScoreBreakdown score = scorer.score(remoteOnly, onsite);
        assertTrue(score.locationScore() < 10.0);
    }

    @Test
    void salaryBelowDesiredReducesSalaryComponent() {
        UUID tenantId = UUID.randomUUID();
        ProfileSnapshot profile = profile(tenantId, "Engineer", "ANY", "MID", 200000, List.of("Java"));
        JobSnapshot job = job(tenantId, "Engineer", true, "MID", 80000, 90000, "Java", "Java");
        MatchScoreBreakdown score = scorer.score(profile, job);
        assertTrue(score.salaryScore() < 10.0);
    }

    @Test
    void parseSeniorityDetectsLevels() {
        assertEquals("JUNIOR", JobMatchScorer.parseSeniority(null, "Junior software engineer").name());
        assertEquals("SENIOR", JobMatchScorer.parseSeniority("senior", "whatever").name());
        assertEquals("PRINCIPAL", JobMatchScorer.parseSeniority(null, "Staff engineer / principal").name());
    }

    private static ProfileSnapshot profile(
            UUID tenantId,
            String headline,
            String remote,
            String seniority,
            Integer salaryMin,
            List<String> skills) {
        return new ProfileSnapshot(
                UUID.randomUUID(),
                tenantId,
                UUID.randomUUID(),
                headline,
                "summary",
                "Remote",
                remote,
                seniority,
                salaryMin,
                salaryMin == null ? null : salaryMin + 20000,
                "USD",
                "resume",
                skills);
    }

    private static JobSnapshot job(
            UUID tenantId,
            String title,
            boolean remote,
            String seniority,
            Integer min,
            Integer max,
            String description,
            String skills) {
        return new JobSnapshot(
                UUID.randomUUID(),
                tenantId,
                title,
                "Acme",
                remote ? "Remote" : "NYC",
                remote,
                seniority,
                "FULL_TIME",
                min,
                max,
                "USD",
                description,
                skills,
                null);
    }
}
