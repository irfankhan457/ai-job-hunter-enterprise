package com.aijobhunter.agent.runtime.domain.workflow;

import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class WorkflowResult {

    private final WorkflowId workflowId;
    private final boolean success;
    private final List<AgentResult> stepResults;
    private final String errorMessage;

    public WorkflowResult(WorkflowId workflowId, boolean success, List<AgentResult> stepResults, String errorMessage) {
        this.workflowId = Objects.requireNonNull(workflowId);
        this.success = success;
        this.stepResults = stepResults == null ? List.of() : Collections.unmodifiableList(List.copyOf(stepResults));
        this.errorMessage = errorMessage;
    }

    public static WorkflowResult ok(WorkflowId id, List<AgentResult> stepResults) {
        return new WorkflowResult(id, true, stepResults, null);
    }

    public static WorkflowResult failed(WorkflowId id, List<AgentResult> stepResults, String error) {
        return new WorkflowResult(id, false, stepResults, error);
    }

    public WorkflowId workflowId() {
        return workflowId;
    }

    public boolean success() {
        return success;
    }

    public List<AgentResult> stepResults() {
        return stepResults;
    }

    public String errorMessage() {
        return errorMessage;
    }
}
