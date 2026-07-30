package com.aijobhunter.agent.runtime.domain.agent;

import java.util.Map;
import java.util.Optional;

/**
 * Outbound port for agent-scoped working memory.
 * Implementations must be thread-safe when shared across executions.
 */
public interface AgentMemory {

    @FunctionalInterface
    interface Factory {
        AgentMemory create();
    }

    void put(String key, Object value);

    Optional<Object> get(String key);

    <T> Optional<T> get(String key, Class<T> type);

    void remove(String key);

    void clear();

    Map<String, Object> snapshot();
}
