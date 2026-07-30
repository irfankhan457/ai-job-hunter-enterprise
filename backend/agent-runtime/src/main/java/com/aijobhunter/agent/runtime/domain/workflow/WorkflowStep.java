package com.aijobhunter.agent.runtime.domain.workflow;

import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.util.Objects;

/**
 * A single step in a workflow, referencing a registered agent type id.
 */
public final class WorkflowStep {

    private final String name;
    private final AgentId agentId;
    private final boolean continueOnFailure;

    public WorkflowStep(String name, AgentId agentId, boolean continueOnFailure) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("step name required");
        }
        this.name = name.trim();
        this.agentId = Objects.requireNonNull(agentId, "agentId");
        this.continueOnFailure = continueOnFailure;
    }

    public static WorkflowStep of(String name, AgentId agentId) {
        return new WorkflowStep(name, agentId, false);
    }

    public String name() {
        return name;
    }

    public AgentId agentId() {
        return agentId;
    }

    public boolean continueOnFailure() {
        return continueOnFailure;
    }
}
