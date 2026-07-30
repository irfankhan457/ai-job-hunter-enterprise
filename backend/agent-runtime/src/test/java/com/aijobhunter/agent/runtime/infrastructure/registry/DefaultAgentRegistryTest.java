package com.aijobhunter.agent.runtime.infrastructure.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.support.EchoAgent;
import org.junit.jupiter.api.Test;

class DefaultAgentRegistryTest {

    @Test
    void registerFindUnregister() {
        DefaultAgentRegistry registry = new DefaultAgentRegistry();
        EchoAgent agent = new EchoAgent("r1");
        registry.register(agent);
        assertTrue(registry.contains(AgentId.of("r1")));
        assertEquals(agent, registry.find(AgentId.of("r1")).orElseThrow());
        registry.unregister(AgentId.of("r1"));
        assertFalse(registry.contains(AgentId.of("r1")));
    }
}
