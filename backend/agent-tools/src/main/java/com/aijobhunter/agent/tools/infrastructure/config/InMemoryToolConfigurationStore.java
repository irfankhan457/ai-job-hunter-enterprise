package com.aijobhunter.agent.tools.infrastructure.config;

import com.aijobhunter.agent.tools.application.port.ToolConfigurationStore;
import com.aijobhunter.agent.tools.domain.ToolId;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryToolConfigurationStore implements ToolConfigurationStore {

    private final ConcurrentHashMap<String, Map<String, Object>> store = new ConcurrentHashMap<>();

    @Override
    public void put(ToolId toolId, Map<String, Object> config) {
        store.put(toolId.value(), Map.copyOf(config == null ? Map.of() : config));
    }

    @Override
    public Optional<Map<String, Object>> get(ToolId toolId) {
        return Optional.ofNullable(store.get(toolId.value()));
    }

    @Override
    public Map<String, Object> getOrEmpty(ToolId toolId) {
        return store.getOrDefault(toolId.value(), Map.of());
    }
}
