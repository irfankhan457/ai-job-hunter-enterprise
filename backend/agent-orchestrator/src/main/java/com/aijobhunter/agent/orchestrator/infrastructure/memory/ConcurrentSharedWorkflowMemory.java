package com.aijobhunter.agent.orchestrator.infrastructure.memory;

import com.aijobhunter.agent.orchestrator.domain.model.SharedWorkflowMemory;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class ConcurrentSharedWorkflowMemory implements SharedWorkflowMemory {

    private final ConcurrentHashMap<String, Object> store = new ConcurrentHashMap<>();

    @Override
    public void put(String key, Object value) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key required");
        }
        if (value == null) {
            store.remove(key);
        } else {
            store.put(key, value);
        }
    }

    @Override
    public Optional<Object> get(String key) {
        return Optional.ofNullable(store.get(key));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        Object v = store.get(key);
        if (v == null || !type.isInstance(v)) {
            return Optional.empty();
        }
        return Optional.of((T) v);
    }

    @Override
    public Map<String, Object> snapshot() {
        return Map.copyOf(store);
    }

    @Override
    public void putAll(Map<String, Object> values) {
        if (values != null) {
            values.forEach(this::put);
        }
    }
}
