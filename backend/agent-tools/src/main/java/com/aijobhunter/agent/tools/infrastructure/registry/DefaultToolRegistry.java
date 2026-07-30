package com.aijobhunter.agent.tools.infrastructure.registry;

import com.aijobhunter.agent.tools.application.port.ToolRegistry;
import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class DefaultToolRegistry implements ToolRegistry {

    private final ConcurrentHashMap<String, Tool> byId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Tool> byIdVersion = new ConcurrentHashMap<>();

    @Override
    public void register(Tool tool) {
        if (tool == null || tool.metadata() == null) {
            throw new IllegalArgumentException("tool and metadata required");
        }
        ToolId id = tool.id();
        ToolVersion v = tool.metadata().version();
        byId.put(id.value(), tool);
        byIdVersion.put(key(id, v), tool);
    }

    @Override
    public void unregister(ToolId toolId) {
        if (toolId == null) {
            return;
        }
        Tool removed = byId.remove(toolId.value());
        if (removed != null) {
            byIdVersion.remove(key(toolId, removed.metadata().version()));
        }
    }

    @Override
    public Optional<Tool> find(ToolId toolId) {
        if (toolId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(byId.get(toolId.value()));
    }

    @Override
    public Optional<Tool> find(ToolId toolId, ToolVersion version) {
        if (toolId == null || version == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(byIdVersion.get(key(toolId, version)));
    }

    @Override
    public Collection<Tool> list() {
        return byId.values().stream().toList();
    }

    @Override
    public List<ToolMetadata> listMetadata() {
        return byId.values().stream().map(Tool::metadata).toList();
    }

    @Override
    public List<Tool> findByCategory(ToolCategory category) {
        return byId.values().stream()
                .filter(t -> t.metadata().category() == category)
                .toList();
    }

    @Override
    public List<Tool> findByCapability(String capability) {
        if (capability == null || capability.isBlank()) {
            return List.of();
        }
        return byId.values().stream()
                .filter(t -> t.metadata().capabilities().contains(capability))
                .toList();
    }

    private static String key(ToolId id, ToolVersion v) {
        return id.value() + "@" + v;
    }
}
