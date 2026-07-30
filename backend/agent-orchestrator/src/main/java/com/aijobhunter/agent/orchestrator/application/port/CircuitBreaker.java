package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.runtime.domain.agent.AgentId;

/**
 * Protects agent invocations from cascading failures.
 */
public interface CircuitBreaker {

    boolean allow(AgentId agentId);

    void recordSuccess(AgentId agentId);

    void recordFailure(AgentId agentId);

    enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    State state(AgentId agentId);
}
