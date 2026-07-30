package com.aijobhunter.agent.runtime.infrastructure.registry;

import com.aijobhunter.agent.runtime.application.port.AgentRegistry;
import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class DefaultAgentRegistry implements AgentRegistry {

    private final ConcurrentHashMap<String, Agent> agents = new ConcurrentHashMap<>();

    @Override
    public void register(Agent agent) {
        if (agent == null || agent.id() == null) {
            throw new IllegalArgumentException("agent and id required");
        }
        agents.put(agent.id().value(), agent);
    }

    @Override
    public void unregister(AgentId agentId) {
        if (agentId != null) {
            agents.remove(agentId.value());
        }
    }

    @Override
    public Optional<Agent> find(AgentId agentId) {
        if (agentId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(agents.get(agentId.value()));
    }

    @Override
    public Collection<Agent> list() {
        return agents.values().stream().toList();
    }

    @Override
    public boolean contains(AgentId agentId) {
        return agentId != null && agents.containsKey(agentId.value());
    }
}
