package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.util.Collection;
import java.util.Optional;

/**
 * Thread-safe registry of agent type definitions.
 */
public interface AgentRegistry {

    void register(Agent agent);

    void unregister(AgentId agentId);

    Optional<Agent> find(AgentId agentId);

    Collection<Agent> list();

    boolean contains(AgentId agentId);
}
