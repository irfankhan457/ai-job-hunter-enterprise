package com.aijobhunter.agent.orchestrator.domain.model;

import java.util.Map;
import java.util.Optional;

/**
 * Thread-safe shared memory across agents in one orchestration.
 */
public interface SharedWorkflowMemory {

    void put(String key, Object value);

    Optional<Object> get(String key);

    <T> Optional<T> get(String key, Class<T> type);

    Map<String, Object> snapshot();

    void putAll(Map<String, Object> values);
}
