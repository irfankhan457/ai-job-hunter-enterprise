package com.aijobhunter.interviewintelligence.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.ExperienceLevel;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeterministicQuestionEngineTest {

    DeterministicQuestionEngine engine;
    InterviewQuestionCatalog catalog;

    @BeforeEach
    void setUp() {
        catalog = new InterviewQuestionCatalog();
        engine = new DeterministicQuestionEngine(catalog);
    }

    @Test
    void selectsWithinMaxAndNoDuplicates() {
        QuestionSelectionCriteria criteria = new QuestionSelectionCriteria(
                "Senior Java Engineer",
                "Spring Boot PostgreSQL Redis Kafka",
                Set.of("java", "spring", "postgresql", "redis", "kafka"),
                Set.of("java", "spring"),
                ExperienceLevel.SENIOR,
                Set.of(),
                Set.of(),
                Set.of(),
                12,
                null);

        List<SelectedCatalogQuestion> result = engine.select(criteria);
        assertFalse(result.isEmpty());
        assertTrue(result.size() <= 12);

        Set<String> bodies = new HashSet<>();
        for (SelectedCatalogQuestion q : result) {
            assertTrue(bodies.add(q.body().toLowerCase()), "duplicate body: " + q.body());
            assertEquals(QuestionSourceDeterministic(q), true);
        }
    }

    private static boolean QuestionSourceDeterministic(SelectedCatalogQuestion q) {
        return q.catalogId() != null && !q.catalogId().isBlank();
    }

    @Test
    void stableOrderingWithoutSeed() {
        QuestionSelectionCriteria criteria = baseCriteria(15, null);
        List<SelectedCatalogQuestion> a = engine.select(criteria);
        List<SelectedCatalogQuestion> b = engine.select(criteria);
        assertEquals(a.size(), b.size());
        for (int i = 0; i < a.size(); i++) {
            assertEquals(a.get(i).catalogId(), b.get(i).catalogId());
            assertEquals(a.get(i).body(), b.get(i).body());
            assertEquals(i + 1, a.get(i).rankOrder());
        }
    }

    @Test
    void seededSelectionIsReproducible() {
        QuestionSelectionCriteria c1 = baseCriteria(10, 99L);
        QuestionSelectionCriteria c2 = baseCriteria(10, 99L);
        List<SelectedCatalogQuestion> a = engine.select(c1);
        List<SelectedCatalogQuestion> b = engine.select(c2);
        assertEquals(a.stream().map(SelectedCatalogQuestion::body).toList(), b.stream().map(SelectedCatalogQuestion::body).toList());
    }

    @Test
    void categoryFilterRespected() {
        QuestionSelectionCriteria criteria = new QuestionSelectionCriteria(
                "Engineer",
                "general",
                Set.of(),
                Set.of(),
                ExperienceLevel.MID,
                Set.of(QuestionCategory.BEHAVIORAL),
                Set.of(),
                Set.of(),
                20,
                null);
        List<SelectedCatalogQuestion> result = engine.select(criteria);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().allMatch(q -> q.category() == QuestionCategory.BEHAVIORAL));
    }

    @Test
    void difficultyFilterRespected() {
        QuestionSelectionCriteria criteria = new QuestionSelectionCriteria(
                "Backend Engineer",
                "Java",
                Set.of("java"),
                Set.of("java"),
                ExperienceLevel.SENIOR,
                Set.of(),
                Set.of(Difficulty.HARD),
                Set.of(),
                20,
                null);
        List<SelectedCatalogQuestion> result = engine.select(criteria);
        assertTrue(result.stream().allMatch(q -> q.difficulty() == Difficulty.HARD));
    }

    @Test
    void catalogMetadataNonEmpty() {
        assertFalse(catalog.categories().isEmpty());
        assertFalse(catalog.technologies().isEmpty());
        assertEquals(3, catalog.difficulties().size());
        assertEquals(4, catalog.experienceLevels().size());
        assertTrue(catalog.active().stream().allMatch(CatalogQuestionTemplate::active));
    }

    private static QuestionSelectionCriteria baseCriteria(int max, Long seed) {
        return new QuestionSelectionCriteria(
                "Senior Backend Engineer",
                "Java Spring PostgreSQL",
                Set.of("java", "spring", "postgresql"),
                Set.of("java"),
                ExperienceLevel.SENIOR,
                Set.of(),
                Set.of(),
                Set.of(),
                max,
                seed);
    }
}
