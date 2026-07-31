package com.aijobhunter.interviewintelligence.infrastructure.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class InMemoryInterviewIntelligenceMetricsTest {

    @Test
    void recordsAllFeatureCounters() {
        InMemoryInterviewIntelligenceMetrics m = new InMemoryInterviewIntelligenceMetrics();
        m.recordQuestionGeneration(true, Duration.ofMillis(12), 5);
        m.recordEnrichment(true, Duration.ofMillis(20), 3);
        m.recordModelAnswer(false, Duration.ofMillis(5), 0);
        m.recordPracticeCritique(true, Duration.ofMillis(8), true);
        m.recordMockSession("create", true, Duration.ofMillis(15));
        m.recordLearningPlan(true, Duration.ofMillis(30), 4);
        m.recordReadiness(true, Duration.ofMillis(10));
        m.recordBackgroundJob("mock_expiry", true, 2);

        assertEquals(1, m.counter("ii.questions.generate.true"));
        assertEquals(5, m.counter("ii.questions.generate.count"));
        assertEquals(1, m.counter("ii.enrichment.true"));
        assertEquals(1, m.counter("ii.model_answer.false"));
        assertEquals(1, m.counter("ii.practice_critique.heuristic"));
        assertEquals(1, m.counter("ii.mock.create.true"));
        assertEquals(4, m.counter("ii.learning_plan.items"));
        assertEquals(1, m.counter("ii.readiness.true"));
        assertEquals(2, m.counter("ii.job.mock_expiry.processed"));
        assertTrue(m.snapshot().size() >= 8);
    }
}
