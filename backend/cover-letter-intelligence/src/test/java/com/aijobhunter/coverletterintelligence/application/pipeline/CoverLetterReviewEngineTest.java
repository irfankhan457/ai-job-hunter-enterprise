package com.aijobhunter.coverletterintelligence.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewResult.AtsMetrics;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CoverLetterReviewEngineTest {

    CoverLetterReviewEngine engine;
    ProfileSnapshot profile;
    JobSnapshot job;
    CompanySnapshot company;

    @BeforeEach
    void setUp() {
        engine = new CoverLetterReviewEngine();
        profile = new ProfileSnapshot(
                UUID.randomUUID(), "Alex", "Backend Engineer", 6, List.of("Java", "Spring"));
        job = new JobSnapshot(
                UUID.randomUUID(), "Backend Engineer", "Acme", List.of("Java", "Spring", "Kafka"));
        company = new CompanySnapshot(UUID.randomUUID(), "Acme Corp", "acme.com", "Software");
    }

    @Test
    void deterministicAtsScoringIsBoundedAndStable() {
        String body = """
                Dear Acme Corp Hiring Team,

                I am writing to express my interest in the Backend Engineer role at Acme Corp.
                I have delivered Java and Spring solutions and improved system reliability.

                Sincerely,
                Alex
                """;

        AtsMetrics a = engine.evaluateAts(body, profile, job, company);
        AtsMetrics b = engine.evaluateAts(body, profile, job, company);

        assertEquals(a.overallAtsScore(), b.overallAtsScore());
        assertTrue(a.overallAtsScore() >= 0 && a.overallAtsScore() <= 100);
        assertTrue(a.keywordDensity() > 0);
        assertTrue(a.missingKeywords().contains("Kafka") || a.keywordDensity() < 100);
        assertTrue(a.sectionCompleteness() > 50);
        assertTrue(a.formattingQuality() > 50);
    }

    @Test
    void reviewProducesFindingsAcrossCategories() {
        String weak = "hello\n\ni want job\n\nthanks";
        CoverLetterReviewResult result = engine.review(weak, profile, job, company);
        assertFalse(result.findings().isEmpty());
        assertTrue(result.dimensionScores().containsKey("ats"));
        assertTrue(result.dimensionScores().containsKey("jobAlignment"));
        assertEquals("DETERMINISTIC", result.mode());
        assertTrue(result.summary().contains("ATS score"));
    }

    @Test
    void neverInventExperienceRequiresBody() {
        assertThrows(IllegalArgumentException.class, () -> engine.review("  ", profile, job, company));
    }

    @Test
    void aiExplanationDoesNotChangeScores() {
        String body = "Dear Hiring Manager,\n\nI use Java.\n\nSincerely,\nAlex";
        CoverLetterReviewResult base = engine.review(body, profile, job, company);
        CoverLetterReviewResult explained = base.withAiExplanation(
                "Scores indicate keyword gaps.", "stub", "cover.letter.review", "1.0.0", "req", 10, 0.7);
        assertEquals(base.ats().overallAtsScore(), explained.ats().overallAtsScore());
        assertEquals("AI_REVIEWED", explained.mode());
        assertTrue(explained.aiExplanation().contains("keyword"));
    }
}
