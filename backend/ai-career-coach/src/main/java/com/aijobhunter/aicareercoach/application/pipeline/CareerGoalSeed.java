package com.aijobhunter.aicareercoach.application.pipeline;

import com.aijobhunter.aicareercoach.domain.model.GoalPriority;
import java.time.LocalDate;
import java.util.List;

/** Deterministic goal proposal before persistence. */
public record CareerGoalSeed(
        String category,
        String title,
        String description,
        String targetRole,
        LocalDate targetDate,
        GoalPriority priority,
        List<String> successCriteria) {

    public CareerGoalSeed {
        successCriteria = successCriteria == null ? List.of() : List.copyOf(successCriteria);
        priority = priority == null ? GoalPriority.MEDIUM : priority;
    }
}
