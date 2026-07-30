package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentContext;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import com.aijobhunter.agent.runtime.domain.policy.RetryPolicy;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Executes agents synchronously or asynchronously with optional retry.
 */
public interface AgentExecutionEngine {

    AgentResult execute(Agent agent, AgentContext context);

    AgentResult execute(Agent agent, AgentContext context, RetryPolicy retryPolicy);

    CompletableFuture<AgentResult> executeAsync(Agent agent, AgentContext context);

    /**
     * Execute by agent type id using factory + registry.
     */
    AgentResult executeById(com.aijobhunter.agent.runtime.domain.agent.AgentId agentId, Map<String, Object> attributes);
}
