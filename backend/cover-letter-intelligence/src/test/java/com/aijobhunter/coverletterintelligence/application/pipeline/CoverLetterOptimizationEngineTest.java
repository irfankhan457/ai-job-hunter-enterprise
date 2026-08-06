package com.aijobhunter.coverletterintelligence.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult.QualityScores;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult.VersionComparison;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CoverLetterOptimizationEngineTest {

    CoverLetterOptimizationEngine engine;
    ProfileSnapshot profile;
    JobSnapshot job;
    CompanySnapshot company;

    @BeforeEach
    void setUp() {
        engine = new CoverLetterOptimizationEngine();
        profile = new ProfileSnapshot(
                UUID.randomUUID(), "Alex Rivera", "Backend Engineer", 6, List.of("Java", "Spring", "SQL"));
        job = new JobSnapshot(
                UUID.randomUUID(), "Senior Backend Engineer", "Acme", List.of("Java", "Spring", "Kafka"));
        company = new CompanySnapshot(UUID.randomUUID(), "Acme Corp", "acme.com", "Software");
    }

    @Test
    void deterministicQualityScoringIsBoundedAndStable() {
        String body = """
                Dear Acme Corp Hiring Team,

                I am writing to express my interest in the Senior Backend Engineer position at Acme Corp.
                As a Backend Engineer with six years of experience, I bring Java and Spring expertise.

                My profile demonstrates Java and Spring skills aligned to this role.

                Sincerely,
                Alex Rivera
                """;

        QualityScores a = engine.score(body, profile, job, company);
        QualityScores b = engine.score(body, profile, job, company);

        assertEquals(a.overallQuality(), b.overallQuality());
        assertTrue(a.overallQuality() >= 0 && a.overallQuality() <= 100);
        assertTrue(a.jobAlignment() >= 0 && a.jobAlignment() <= 100);
        assertTrue(a.skillCoverage() > 0);
        assertTrue(a.keywordCoverage() > 0);
        assertTrue(a.atsCompatibility() >= 0);
        assertTrue(a.professionalTone() > 50);
    }

    @Test
    void producesOptimizationSuggestionsForMissingKeywords() {
        String body = """
                Dear Hiring Manager,

                I am interested in this opportunity. I am a hard worker.

                Sincerely,
                Alex
                """;

        CoverLetterOptimizationResult result =
                engine.analyze(body, profile, job, company, null, null, "MANUAL", null, "current");

        assertFalse(result.suggestions().isEmpty());
        assertTrue(result.suggestions().stream()
                .anyMatch(s -> s.message().toLowerCase().contains("java")
                        || s.code().contains("KEYWORD")
                        || s.code().contains("ATS")));
        assertEquals("DETERMINISTIC", result.mode());
    }

    @Test
    void versionComparisonDetectsAddedAndChangedParagraphs() {
        String previous = """
                Dear Hiring Manager,

                I am applying for Backend Engineer.

                Sincerely,
                Alex
                """;
        String current = """
                Dear Acme Corp Hiring Team,

                I am applying for Senior Backend Engineer at Acme Corp with Java and Spring.

                I also highlight leadership ownership from six years of experience.

                Sincerely,
                Alex Rivera
                """;

        QualityScores prevScores = engine.score(previous, profile, job, company);
        QualityScores currScores = engine.score(current, profile, job, company);
        VersionComparison comparison = engine.compareVersions(
                previous, current, prevScores, currScores, "MANUAL", "AI", "previous", "current");

        assertEquals("previous", comparison.baseLabel());
        assertEquals("current", comparison.targetLabel());
        assertEquals("MANUAL", comparison.baseSource());
        assertEquals("AI", comparison.targetSource());
        assertTrue(!comparison.addedSections().isEmpty()
                || !comparison.removedSections().isEmpty()
                || !comparison.changedParagraphs().isEmpty());
        assertNotNull(comparison.qualityDelta());
        assertTrue(currScores.overallQuality() >= prevScores.overallQuality()
                || comparison.improvementScore() >= 0);
    }

    @Test
    void neverInventExperienceInScoringPath() {
        String body = "Dear Hiring Manager,\n\nHello.\n\nSincerely,\nAlex";
        QualityScores scores = engine.score(body, profile, job, company);
        // missing skills should lower coverage, not invent them into body analysis side-effects
        assertTrue(scores.skillCoverage() < 100);
        assertThrows(IllegalArgumentException.class, () -> engine.analyze(
                "  ", profile, job, company, null, null, null, null, null));
    }

    @Test
    void analyzeIncludesComparisonWhenCompareBodyProvided() {
        String body = "Dear Acme Corp,\n\nI use Java and Spring for Backend Engineer roles.\n\nSincerely,\nAlex";
        String compare = "Dear Hiring Manager,\n\nHello world.\n\nRegards,\nAlex";
        CoverLetterOptimizationResult result = engine.analyze(
                body, profile, job, company, compare, "MANUAL", "AI", "previous", "current");
        assertNotNull(result.comparison());
        assertTrue(result.comparison().qualityDelta() != 0
                || !result.comparison().changedParagraphs().isEmpty()
                || !result.comparison().addedSections().isEmpty());
    }
}
