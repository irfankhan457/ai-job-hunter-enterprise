package com.aijobhunter.agent.runtime.infrastructure.registry;

import com.aijobhunter.agent.runtime.application.port.ToolRegistry;
import com.aijobhunter.agent.runtime.domain.tool.Tool;
import com.aijobhunter.agent.runtime.domain.tool.ToolId;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class DefaultToolRegistry implements ToolRegistry {

    private final ConcurrentHashMap<String, Tool> tools = new ConcurrentHashMap<>();

    @Override
    public void register(Tool tool) {
        if (tool == null || tool.id() == null) {
            throw new IllegalArgumentException("tool and id required");
        }
        tools.put(tool.id().value(), tool);
    }

    @Override
    public void unregister(ToolId toolId) {
        if (toolId != null) {
            tools.remove(toolId.value());
        }
    }

    @Override
    public Optional<Tool> find(ToolId toolId) {
        if (toolId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(tools.get(toolId.value()));
    }

    @Override
    public Collection<Tool> list() {
        return tools.values().stream().toList();
    }
}
