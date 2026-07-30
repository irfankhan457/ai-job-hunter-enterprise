package com.aijobhunter.agent.runtime.support;

import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentContext;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import java.util.concurrent.atomic.AtomicInteger;

public final class FailingAgent implements Agent {

    private final AgentId id;
    private final AtomicInteger attempts = new AtomicInteger();
    private final int failuresBeforeSuccess;

    public FailingAgent(String id, int failuresBeforeSuccess) {
        this.id = AgentId.of(id);
        this.failuresBeforeSuccess = failuresBeforeSuccess;
    }

    @Override
    public AgentId id() {
        return id;
    }

    @Override
    public String name() {
        return "failing";
    }

    public int attempts() {
        return attempts.get();
    }

    @Override
    public AgentResult execute(AgentContext context) {
        int n = attempts.incrementAndGet();
        if (n <= failuresBeforeSuccess) {
            throw new IllegalStateException("fail-" + n);
        }
        return AgentResult.success(id, context.executionId(), "ok-after-" + n);
    }
}
