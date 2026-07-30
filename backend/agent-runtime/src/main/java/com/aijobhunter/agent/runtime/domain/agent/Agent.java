package com.aijobhunter.agent.runtime.domain.agent;

/**
 * Inbound contract for a runnable agent. Implementations must be side-effect free except via
 * context ports (memory, tools, event bus). No provider-specific or business domain code.
 */
public interface Agent {

    /**
     * Stable type id used for registration and discovery (not execution instance id).
     */
    AgentId id();

    /**
     * Human-readable name for logs and metrics.
     */
    String name();

    /**
     * Optional description for plugin catalogs.
     */
    default String description() {
        return "";
    }

    /**
     * Execute the agent for the given context.
     * Implementations should check {@link AgentContext#isCancelled()} periodically for long runs.
     */
    AgentResult execute(AgentContext context) throws Exception;
}
