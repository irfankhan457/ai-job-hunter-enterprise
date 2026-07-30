package com.aijobhunter.agent.runtime.domain.event;

/**
 * Standard event type constants for the agent runtime (not business events).
 */
public final class AgentEventTypes {

    public static final String AGENT_STARTED = "agent.started";
    public static final String AGENT_SUCCEEDED = "agent.succeeded";
    public static final String AGENT_FAILED = "agent.failed";
    public static final String AGENT_CANCELLED = "agent.cancelled";
    public static final String TOOL_INVOKED = "tool.invoked";
    public static final String WORKFLOW_STARTED = "workflow.started";
    public static final String WORKFLOW_COMPLETED = "workflow.completed";

    private AgentEventTypes() {
    }
}
