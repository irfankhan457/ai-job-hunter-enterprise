package com.aijobhunter.coverletterintelligence.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import com.aijobhunter.coverletterintelligence.domain.model.Language;
import com.aijobhunter.coverletterintelligence.domain.model.Tone;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CoverLetterGenerationEngineTest {

    CoverLetterGenerationEngine engine;
    UUID profileId;
    UUID jobId;
    UUID companyId;

    @BeforeEach
    void setUp() {
        engine = new CoverLetterGenerationEngine();
        profileId = UUID.randomUUID();
        jobId = UUID.randomUUID();
        companyId = UUID.randomUUID();
    }

    @Test
    void deterministicStructureContainsAllSections() {
        ProfileSnapshot profile = new ProfileSnapshot(
                profileId, "Alex Rivera", "Backend Engineer", 6, List.of("Java", "Spring", "SQL"));
        JobSnapshot job = new JobSnapshot(jobId, "Senior Backend Engineer", "Acme", List.of("Java", "Kafka"));
        CompanySnapshot company = new CompanySnapshot(companyId, "Acme Corp", "acme.com", "Software");
        ApplicationSnapshot app = new ApplicationSnapshot(UUID.randomUUID(), profileId, jobId, "APPLIED");

        CoverLetterDraft draft =
                engine.generate(profile, job, company, app, Tone.PROFESSIONAL, Language.EN);

        assertTrue(draft.greeting().contains("Acme Corp") || draft.greeting().contains("Hiring"));
        assertTrue(draft.opening().contains("Senior Backend Engineer") || draft.opening().contains("Alex"));
        assertFalse(draft.experienceSummary().isBlank());
        assertFalse(draft.matchingSkills().isBlank());
        assertFalse(draft.achievements().isBlank());
        assertFalse(draft.companyAlignment().isBlank());
        assertFalse(draft.closing().isBlank());
        assertEquals(List.of("Java"), draft.matchedSkillList());
        assertEquals("DETERMINISTIC", draft.mode());
        assertTrue(draft.confidence() > 0.3);
        assertTrue(draft.toPlainBody().contains(draft.greeting()));
        assertTrue(draft.toPlainBody().contains("Sincerely"));
    }

    @Test
    void neverInventsSkillsNotOnProfile() {
        ProfileSnapshot profile =
                new ProfileSnapshot(profileId, "Alex", "Engineer", 3, List.of("Java"));
        JobSnapshot job = new JobSnapshot(jobId, "Engineer", "Acme", List.of("Rust", "Go"));

        CoverLetterDraft draft = engine.generate(profile, job, null, null, Tone.CONFIDENT, Language.EN);

        assertTrue(draft.matchedSkillList().isEmpty());
        assertFalse(draft.matchingSkills().toLowerCase().contains("rust"));
        assertFalse(draft.matchingSkills().toLowerCase().contains("go"));
        assertFalse(draft.toPlainBody().toLowerCase().contains("invented"));
    }

    @Test
    void sameInputsProduceSameStructure() {
        ProfileSnapshot profile =
                new ProfileSnapshot(profileId, "Alex", "Engineer", 5, List.of("Java", "Spring"));
        JobSnapshot job = new JobSnapshot(jobId, "Backend", "Acme", List.of("Java"));

        CoverLetterDraft a = engine.generate(profile, job, null, null, Tone.PROFESSIONAL, Language.EN);
        CoverLetterDraft b = engine.generate(profile, job, null, null, Tone.PROFESSIONAL, Language.EN);

        assertEquals(a.greeting(), b.greeting());
        assertEquals(a.opening(), b.opening());
        assertEquals(a.experienceSummary(), b.experienceSummary());
        assertEquals(a.matchingSkills(), b.matchingSkills());
        assertEquals(a.achievements(), b.achievements());
        assertEquals(a.companyAlignment(), b.companyAlignment());
        assertEquals(a.matchedSkillList(), b.matchedSkillList());
        assertEquals(a.toPlainBody(), b.toPlainBody());
    }

    @Test
    void requiresProfileAndJob() {
        assertThrows(
                IllegalArgumentException.class,
                () -> engine.generate(null, new JobSnapshot(jobId, "T", "C", List.of()), null, null, null, null));
        assertThrows(
                IllegalArgumentException.class,
                () -> engine.generate(
                        new ProfileSnapshot(profileId, "A", "H", 1, List.of()), null, null, null, null, null));
    }

    @Test
    void withAiEnrichmentPreservesStructureAndUpdatesMode() {
        ProfileSnapshot profile =
                new ProfileSnapshot(profileId, "Alex", "Engineer", 5, List.of("Java"));
        JobSnapshot job = new JobSnapshot(jobId, "Backend", "Acme", List.of("Java"));
        CoverLetterDraft base = engine.generate(profile, job, null, null, Tone.PROFESSIONAL, Language.EN);

        CoverLetterDraft enriched = base.withAiEnrichment(
                "Dear Team,",
                "Polished opening.",
                null,
                null,
                null,
                null,
                "Best regards,\nAlex",
                0.8,
                "stub",
                "cover.letter.generate",
                "1.0.0",
                "req-1",
                42);

        assertEquals("Dear Team,", enriched.greeting());
        assertEquals("Polished opening.", enriched.opening());
        assertEquals(base.experienceSummary(), enriched.experienceSummary());
        assertEquals("AI_ENRICHED", enriched.mode());
        assertEquals("stub", enriched.providerId());
        assertEquals("1.0.0", enriched.promptVersion());
        assertEquals(42, enriched.tokensUsed());
        assertEquals(List.of("Java"), enriched.matchedSkillList());
    }
}
