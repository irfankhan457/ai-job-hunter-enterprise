package com.aijobhunter.agent.orchestrator.domain.model;

public enum OrchestrationStatus {
    PENDING,
    RUNNING,
    SUCCEEDED,
    FAILED,
    PARTIAL,
    COMPENSATING,
    COMPENSATED,
    TIMED_OUT,
    CANCELLED
}
