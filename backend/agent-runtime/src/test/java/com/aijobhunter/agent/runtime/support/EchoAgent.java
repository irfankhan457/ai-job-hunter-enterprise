package com.aijobhunter.agent.runtime.support;

import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentContext;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;

/** Test-only agent with no business domain. */
public final class EchoAgent implements Agent {

    private final AgentId id;

    public EchoAgent(String id) {
        this.id = AgentId.of(id);
    }

    @Override
    public AgentId id() {
        return id;
    }

    @Override
    public String name() {
        return "echo";
    }

    @Override
    public AgentResult execute(AgentContext context) {
        Object input = context.attribute("input").orElse("ping");
        context.memory().put("last", input);
        return AgentResult.success(id, context.executionId(), "echo:" + input);
    }
}
