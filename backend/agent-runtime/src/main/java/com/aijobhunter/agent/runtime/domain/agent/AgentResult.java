package com.aijobhunter.agent.runtime.domain.agent;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable outcome of an agent execution.
 */
public final class AgentResult {

    private final AgentId agentId;
    private final String executionId;
    private final AgentStatus status;
    private final Object output;
    private final String errorMessage;
    private final Map<String, Object> metadata;
    private final Instant completedAt;

    private AgentResult(
            AgentId agentId,
            String executionId,
            AgentStatus status,
            Object output,
            String errorMessage,
            Map<String, Object> metadata,
            Instant completedAt) {
        this.agentId = Objects.requireNonNull(agentId, "agentId");
        this.executionId = Objects.requireNonNull(executionId, "executionId");
        this.status = Objects.requireNonNull(status, "status");
        this.output = output;
        this.errorMessage = errorMessage;
        this.metadata = metadata == null ? Map.of() : Collections.unmodifiableMap(metadata);
        this.completedAt = completedAt == null ? Instant.now() : completedAt;
    }

    public static AgentResult success(AgentId agentId, String executionId, Object output) {
        return new AgentResult(agentId, executionId, AgentStatus.SUCCEEDED, output, null, Map.of(), Instant.now());
    }

    public static AgentResult success(
            AgentId agentId, String executionId, Object output, Map<String, Object> metadata) {
        return new AgentResult(agentId, executionId, AgentStatus.SUCCEEDED, output, null, metadata, Instant.now());
    }

    public static AgentResult failure(AgentId agentId, String executionId, String errorMessage) {
        return new AgentResult(agentId, executionId, AgentStatus.FAILED, null, errorMessage, Map.of(), Instant.now());
    }

    public static AgentResult cancelled(AgentId agentId, String executionId) {
        return new AgentResult(agentId, executionId, AgentStatus.CANCELLED, null, "cancelled", Map.of(), Instant.now());
    }

    public static AgentResult timedOut(AgentId agentId, String executionId) {
        return new AgentResult(agentId, executionId, AgentStatus.TIMED_OUT, null, "timed out", Map.of(), Instant.now());
    }

    public AgentId agentId() {
        return agentId;
    }

    public String executionId() {
        return executionId;
    }

    public AgentStatus status() {
        return status;
    }

    public Optional<Object> output() {
        return Optional.ofNullable(output);
    }

    public Optional<String> errorMessage() {
        return Optional.ofNullable(errorMessage);
    }

    public Map<String, Object> metadata() {
        return metadata;
    }

    public Instant completedAt() {
        return completedAt;
    }

    public boolean isSuccess() {
        return status == AgentStatus.SUCCEEDED;
    }
}
