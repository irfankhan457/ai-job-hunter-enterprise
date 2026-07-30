package com.aijobhunter.agent.orchestrator.domain.model;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class OrchestrationResult {

    private final String orchestrationId;
    private final String planId;
    private final OrchestrationStatus status;
    private final List<NodeExecutionRecord> nodeRecords;
    private final Map<String, Object> aggregatedOutputs;
    private final String errorMessage;
    private final Instant startedAt;
    private final Instant finishedAt;

    public OrchestrationResult(
            String orchestrationId,
            String planId,
            OrchestrationStatus status,
            List<NodeExecutionRecord> nodeRecords,
            Map<String, Object> aggregatedOutputs,
            String errorMessage,
            Instant startedAt,
            Instant finishedAt) {
        this.orchestrationId = Objects.requireNonNull(orchestrationId);
        this.planId = Objects.requireNonNull(planId);
        this.status = Objects.requireNonNull(status);
        this.nodeRecords = nodeRecords == null ? List.of() : List.copyOf(nodeRecords);
        this.aggregatedOutputs =
                aggregatedOutputs == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(aggregatedOutputs));
        this.errorMessage = errorMessage;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
    }

    public String orchestrationId() {
        return orchestrationId;
    }

    public String planId() {
        return planId;
    }

    public OrchestrationStatus status() {
        return status;
    }

    public List<NodeExecutionRecord> nodeRecords() {
        return nodeRecords;
    }

    public Map<String, Object> aggregatedOutputs() {
        return aggregatedOutputs;
    }

    public String errorMessage() {
        return errorMessage;
    }

    public Instant startedAt() {
        return startedAt;
    }

    public Instant finishedAt() {
        return finishedAt;
    }

    public boolean success() {
        return status == OrchestrationStatus.SUCCEEDED || status == OrchestrationStatus.PARTIAL;
    }
}
