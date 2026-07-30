package com.aijobhunter.agent.runtime.domain.agent;

/**
 * Lifecycle status of an agent instance or execution.
 */
public enum AgentStatus {
    CREATED,
    READY,
    RUNNING,
    SUCCEEDED,
    FAILED,
    CANCELLED,
    TIMED_OUT,
    STOPPED
}
