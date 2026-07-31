package com.aijobhunter.interviewintelligence.application.port;

import java.time.Duration;
import java.util.Map;

/**
 * Observability port for Interview Intelligence use-cases.
 * Pattern matches ai-platform {@code AIProviderMetrics} (in-memory counters).
 */
public interface InterviewIntelligenceMetrics {

    void recordQuestionGeneration(boolean success, Duration duration, int count);

    void recordEnrichment(boolean success, Duration duration, int count);

    void recordModelAnswer(boolean success, Duration duration, int count);

    void recordPracticeCritique(boolean success, Duration duration, boolean heuristic);

    void recordMockSession(String action, boolean success, Duration duration);

    void recordLearningPlan(boolean success, Duration duration, int itemCount);

    void recordReadiness(boolean success, Duration duration);

    void recordBackgroundJob(String jobName, boolean success, int processed);

    long counter(String name);

    Map<String, Long> snapshot();
}
