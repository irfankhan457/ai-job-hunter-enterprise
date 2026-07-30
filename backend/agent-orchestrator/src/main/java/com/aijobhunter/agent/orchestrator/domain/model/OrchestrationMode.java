package com.aijobhunter.agent.orchestrator.domain.model;

/**
 * How a plan (or node group) should be scheduled.
 */
public enum OrchestrationMode {
    SEQUENTIAL,
    PARALLEL,
    DAG,
    CONDITIONAL
}
