package com.aijobhunter.candidateintelligence.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.ExperienceSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.SkillSnapshot;
import com.aijobhunter.candidateintelligence.domain.model.RoleFamily;
import com.aijobhunter.candidateintelligence.domain.model.SeniorityBand;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CandidateAnalysisEngineTest {

    private final CandidateAnalysisEngine engine = new CandidateAnalysisEngine();

    @Test
    void normalizesClassifiesAndScoresBackendProfile() {
        ProfileSnapshot profile = sampleBackendProfile();
        var report = engine.analyze(profile);

        assertTrue(report.getNormalizedSkills().contains("java"));
        assertTrue(report.getNormalizedSkills().contains("postgresql"));
        assertTrue(report.getDuplicateSkillsRemoved().contains("JS")
                || report.getNormalizedSkills().contains("javascript"));
        assertEquals(RoleFamily.BACKEND_ENGINEER, report.getPrimaryRole());
        assertEquals(SeniorityBand.SENIOR, report.getSeniority());
        assertFalse(report.getMissingSkills().isEmpty());
        assertFalse(report.getCareerTimeline().isEmpty());
        assertTrue(report.getCareerStrengthScore() > 0.3);
        assertTrue(report.getProfileQualityScore() > 0.3);
        assertTrue(report.getResumeCompletenessScore() > 0.4);
        assertFalse(report.getAtsKeywords().isEmpty());
        assertFalse(report.getCandidateSummary().isBlank());
        assertFalse(report.getAuditTrail().isEmpty());
        assertFalse(report.getTechnologyTaxonomy().isEmpty());
        assertFalse(report.getTechnicalStackGroups().isEmpty());
    }

    private static ProfileSnapshot sampleBackendProfile() {
        return new ProfileSnapshot(
                UUID.randomUUID(),
                "Alex Backend",
                "Senior Backend Engineer",
                "Builds APIs and services in Java.",
                "alex@example.com",
                "SENIOR",
                7,
                List.of(
                        new SkillSnapshot("Java"),
                        new SkillSnapshot("Spring Boot"),
                        new SkillSnapshot("Postgres"),
                        new SkillSnapshot("JS"),
                        new SkillSnapshot("JavaScript")),
                List.of(new ExperienceSnapshot(
                        "Senior Backend Engineer",
                        "Acme",
                        LocalDate.of(2019, 1, 1),
                        null,
                        true,
                        "Java Spring APIs")),
                List.of(),
                List.of(),
                0);
    }
}
