package com.aijobhunter.interviewintelligence.application.pipeline;

import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.ExperienceLevel;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import java.util.List;
import java.util.Set;

/**
 * Immutable catalog entry for deterministic interview questions.
 */
public record CatalogQuestionTemplate(
        String catalogId,
        QuestionCategory category,
        Difficulty difficulty,
        Set<String> technologies,
        Set<ExperienceLevel> experienceLevels,
        Set<String> roleKeywords,
        List<String> tags,
        boolean active,
        String bodyTemplate) {

    public CatalogQuestionTemplate {
        if (catalogId == null || catalogId.isBlank()) {
            throw new IllegalArgumentException("catalogId required");
        }
        if (category == null || difficulty == null || bodyTemplate == null || bodyTemplate.isBlank()) {
            throw new IllegalArgumentException("category, difficulty and bodyTemplate required");
        }
        technologies = technologies == null ? Set.of() : Set.copyOf(technologies);
        experienceLevels = experienceLevels == null ? Set.of() : Set.copyOf(experienceLevels);
        roleKeywords = roleKeywords == null ? Set.of() : Set.copyOf(roleKeywords);
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}
