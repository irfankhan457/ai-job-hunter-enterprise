package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.util.Map;

/**
 * Creates agent instances (or resolves prototypes) for execution.
 */
public interface AgentFactory {

    /**
     * Resolve a registered agent by type id. Default implementations may return the same
     * prototype instance when agents are stateless.
     */
    Agent create(AgentId agentId);

    /**
     * Optional factory with construction attributes for parameterized agents.
     */
    default Agent create(AgentId agentId, Map<String, Object> attributes) {
        return create(agentId);
    }
}
