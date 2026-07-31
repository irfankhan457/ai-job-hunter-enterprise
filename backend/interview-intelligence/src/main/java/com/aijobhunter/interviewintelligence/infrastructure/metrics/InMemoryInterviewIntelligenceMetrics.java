package com.aijobhunter.interviewintelligence.infrastructure.metrics;

import com.aijobhunter.interviewintelligence.application.port.InterviewIntelligenceMetrics;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * In-process counters for Interview Intelligence (same style as ai-platform metrics).
 */
@Component
public class InMemoryInterviewIntelligenceMetrics implements InterviewIntelligenceMetrics {

    private final ConcurrentHashMap<String, LongAdder> counters = new ConcurrentHashMap<>();

    @Override
    public void recordQuestionGeneration(boolean success, Duration duration, int count) {
        increment("ii.questions.generate." + success);
        add("ii.questions.generate.count", count);
        addDuration("ii.questions.generate", duration);
    }

    @Override
    public void recordEnrichment(boolean success, Duration duration, int count) {
        increment("ii.enrichment." + success);
        add("ii.enrichment.count", count);
        addDuration("ii.enrichment", duration);
    }

    @Override
    public void recordModelAnswer(boolean success, Duration duration, int count) {
        increment("ii.model_answer." + success);
        add("ii.model_answer.count", count);
        addDuration("ii.model_answer", duration);
    }

    @Override
    public void recordPracticeCritique(boolean success, Duration duration, boolean heuristic) {
        increment("ii.practice_critique." + success);
        if (heuristic) {
            increment("ii.practice_critique.heuristic");
        }
        addDuration("ii.practice_critique", duration);
    }

    @Override
    public void recordMockSession(String action, boolean success, Duration duration) {
        String a = action == null ? "unknown" : action.toLowerCase();
        increment("ii.mock." + a + "." + success);
        addDuration("ii.mock." + a, duration);
    }

    @Override
    public void recordLearningPlan(boolean success, Duration duration, int itemCount) {
        increment("ii.learning_plan." + success);
        add("ii.learning_plan.items", itemCount);
        addDuration("ii.learning_plan", duration);
    }

    @Override
    public void recordReadiness(boolean success, Duration duration) {
        increment("ii.readiness." + success);
        addDuration("ii.readiness", duration);
    }

    @Override
    public void recordBackgroundJob(String jobName, boolean success, int processed) {
        String j = jobName == null ? "unknown" : jobName;
        increment("ii.job." + j + "." + success);
        add("ii.job." + j + ".processed", processed);
    }

    @Override
    public long counter(String name) {
        LongAdder a = counters.get(name);
        return a == null ? 0L : a.sum();
    }

    @Override
    public Map<String, Long> snapshot() {
        return counters.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, e -> e.getValue().sum()));
    }

    private void increment(String name) {
        counters.computeIfAbsent(name, k -> new LongAdder()).increment();
    }

    private void add(String name, long value) {
        if (value <= 0) {
            return;
        }
        counters.computeIfAbsent(name, k -> new LongAdder()).add(value);
    }

    private void addDuration(String prefix, Duration duration) {
        if (duration == null) {
            return;
        }
        counters.computeIfAbsent(prefix + ".duration.ms", k -> new LongAdder()).add(duration.toMillis());
    }
}
