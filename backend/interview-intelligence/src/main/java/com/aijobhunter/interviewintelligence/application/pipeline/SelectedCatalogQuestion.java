package com.aijobhunter.interviewintelligence.application.pipeline;

import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import java.util.List;

/**
 * Result of deterministic selection before persistence.
 */
public record SelectedCatalogQuestion(
        String catalogId,
        QuestionCategory category,
        Difficulty difficulty,
        String body,
        List<String> tags,
        int matchScore,
        int rankOrder) {
}
