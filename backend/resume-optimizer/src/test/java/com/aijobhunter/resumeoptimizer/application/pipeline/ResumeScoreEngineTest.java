package com.aijobhunter.resumeoptimizer.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.resumeoptimizer.domain.model.OptimizedResume;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ResumeScoreEngineTest {

    private final ResumeScoreEngine engine = new ResumeScoreEngine();

    @Test
    void scoresHigherWhenKeywordsPresent() {
        OptimizedResume weak = new OptimizedResume();
        weak.setDisplayName("Alex");
        weak.setSummary("Developer");
        weak.getSkills().add("Excel");

        OptimizedResume strong = new OptimizedResume();
        strong.setDisplayName("Alex");
        strong.setHeadline("Backend Engineer");
        strong.setSummary("Builds services with Java and Spring Boot for scalable systems.");
        strong.getSkills().add("Java");
        strong.getSkills().add("Spring");
        strong.getSkills().add("PostgreSQL");
        strong.getExperiences()
                .add(new OptimizedResume.ExperienceBullet(
                        "Backend Engineer", "Acme", "Delivered APIs improving latency by 30%."));

        Set<String> keywords = Set.of("java", "spring", "postgresql");
        var weakScore = engine.score(weak, keywords);
        var strongScore = engine.score(strong, keywords);

        assertTrue(strongScore.overallScore() > weakScore.overallScore());
        assertTrue(strongScore.keywordCoverage() > weakScore.keywordCoverage());
        assertTrue(strongScore.missingKeywords().isEmpty());
        assertTrue(weakScore.missingKeywords().contains("java"));
    }
}
