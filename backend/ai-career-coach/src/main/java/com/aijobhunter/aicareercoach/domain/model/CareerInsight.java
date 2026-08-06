package com.aijobhunter.aicareercoach.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Value object representing AI or deterministic career insights attached to a workspace.
 * Persisted as JSON on {@link CareerCoachWorkspace}.
 */
public final class CareerInsight {

    private final String summary;
    private final List<String> strengths;
    private final List<String> growthAreas;
    private final List<String> marketSignals;
    private final Double confidence;
    private final Instant generatedAt;

    public CareerInsight(
            String summary,
            List<String> strengths,
            List<String> growthAreas,
            List<String> marketSignals,
            Double confidence,
            Instant generatedAt) {
        this.summary = summary;
        this.strengths = strengths == null ? List.of() : List.copyOf(strengths);
        this.growthAreas = growthAreas == null ? List.of() : List.copyOf(growthAreas);
        this.marketSignals = marketSignals == null ? List.of() : List.copyOf(marketSignals);
        this.confidence = confidence;
        this.generatedAt = generatedAt;
    }

    public String summary() {
        return summary;
    }

    public List<String> strengths() {
        return strengths;
    }

    public List<String> growthAreas() {
        return growthAreas;
    }

    public List<String> marketSignals() {
        return marketSignals;
    }

    public Double confidence() {
        return confidence;
    }

    public Instant generatedAt() {
        return generatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CareerInsight that)) {
            return false;
        }
        return Objects.equals(summary, that.summary)
                && Objects.equals(strengths, that.strengths)
                && Objects.equals(growthAreas, that.growthAreas)
                && Objects.equals(marketSignals, that.marketSignals)
                && Objects.equals(confidence, that.confidence)
                && Objects.equals(generatedAt, that.generatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(summary, strengths, growthAreas, marketSignals, confidence, generatedAt);
    }
}
