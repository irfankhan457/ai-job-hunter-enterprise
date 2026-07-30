package com.aijobhunter.agent.orchestrator.domain.event;

public final class OrchestratorEventTypes {

    public static final String ORCHESTRATION_STARTED = "orchestration.started";
    public static final String ORCHESTRATION_COMPLETED = "orchestration.completed";
    public static final String NODE_STARTED = "orchestration.node.started";
    public static final String NODE_COMPLETED = "orchestration.node.completed";
    public static final String NODE_SKIPPED = "orchestration.node.skipped";
    public static final String COMPENSATION_STARTED = "orchestration.compensation.started";
    public static final String COMPENSATION_COMPLETED = "orchestration.compensation.completed";

    private OrchestratorEventTypes() {
    }
}
