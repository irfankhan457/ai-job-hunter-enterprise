package com.aijobhunter.agent.orchestrator.domain.model;

import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import java.time.Instant;
import java.util.Objects;

public final class NodeExecutionRecord {

    private final NodeId nodeId;
    private final OrchestrationStatus status;
    private final AgentResult agentResult;
    private final Instant startedAt;
    private final Instant finishedAt;
    private final String errorMessage;

    public NodeExecutionRecord(
            NodeId nodeId,
            OrchestrationStatus status,
            AgentResult agentResult,
            Instant startedAt,
            Instant finishedAt,
            String errorMessage) {
        this.nodeId = Objects.requireNonNull(nodeId);
        this.status = Objects.requireNonNull(status);
        this.agentResult = agentResult;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
        this.errorMessage = errorMessage;
    }

    public NodeId nodeId() {
        return nodeId;
    }

    public OrchestrationStatus status() {
        return status;
    }

    public AgentResult agentResult() {
        return agentResult;
    }

    public Instant startedAt() {
        return startedAt;
    }

    public Instant finishedAt() {
        return finishedAt;
    }

    public String errorMessage() {
        return errorMessage;
    }
}
