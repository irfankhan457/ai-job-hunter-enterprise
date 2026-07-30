package com.aijobhunter.agent.runtime.infrastructure.factory;

import com.aijobhunter.agent.runtime.application.port.AgentFactory;
import com.aijobhunter.agent.runtime.application.port.AgentRegistry;
import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.util.Objects;

/**
 * Resolves agent prototypes from the registry (stateless agents are shared safely).
 */
public final class DefaultAgentFactory implements AgentFactory {

    private final AgentRegistry registry;

    public DefaultAgentFactory(AgentRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    @Override
    public Agent create(AgentId agentId) {
        return registry
                .find(agentId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown agent: " + agentId));
    }
}
