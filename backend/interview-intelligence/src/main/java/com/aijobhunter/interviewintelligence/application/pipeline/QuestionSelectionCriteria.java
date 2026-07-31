package com.aijobhunter.interviewintelligence.application.pipeline;

import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.ExperienceLevel;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Inputs for deterministic question selection.
 */
public record QuestionSelectionCriteria(
        String jobTitle,
        String jobDescription,
        Set<String> jobSkills,
        Set<String> profileSkills,
        ExperienceLevel experienceLevel,
        Set<QuestionCategory> categories,
        Set<Difficulty> difficulties,
        Set<String> technologiesFilter,
        int maxQuestions,
        Long seed) {

    public static final int DEFAULT_MAX = 20;
    public static final int ABSOLUTE_MAX = 50;

    public QuestionSelectionCriteria {
        jobTitle = jobTitle == null ? "" : jobTitle;
        jobDescription = jobDescription == null ? "" : jobDescription;
        jobSkills = normalizeSkills(jobSkills);
        profileSkills = normalizeSkills(profileSkills);
        experienceLevel = experienceLevel == null ? ExperienceLevel.MID : experienceLevel;
        categories = categories == null || categories.isEmpty() ? Set.of() : Set.copyOf(categories);
        difficulties = difficulties == null || difficulties.isEmpty() ? Set.of() : Set.copyOf(difficulties);
        technologiesFilter =
                technologiesFilter == null || technologiesFilter.isEmpty()
                        ? Set.of()
                        : normalizeSkills(technologiesFilter);
        if (maxQuestions <= 0) {
            maxQuestions = DEFAULT_MAX;
        }
        maxQuestions = Math.min(maxQuestions, ABSOLUTE_MAX);
    }

    public Set<String> allSkills() {
        return java.util.stream.Stream.concat(jobSkills.stream(), profileSkills.stream())
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    public String jobTextLower() {
        return (jobTitle + " " + jobDescription).toLowerCase(Locale.ROOT);
    }

    private static Set<String> normalizeSkills(Set<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return Set.of();
        }
        return skills.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }

    public static Set<String> normalizeSkillList(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return Set.of();
        }
        return normalizeSkills(Set.copyOf(skills));
    }
}
