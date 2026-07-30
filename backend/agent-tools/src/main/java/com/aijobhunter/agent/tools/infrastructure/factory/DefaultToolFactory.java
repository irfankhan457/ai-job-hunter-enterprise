package com.aijobhunter.agent.tools.infrastructure.factory;

import com.aijobhunter.agent.tools.application.port.ToolConfigurationStore;
import com.aijobhunter.agent.tools.application.port.ToolFactory;
import com.aijobhunter.agent.tools.application.port.ToolRegistry;
import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolNotFoundException;
import java.util.Map;
import java.util.Objects;

public final class DefaultToolFactory implements ToolFactory {

    private final ToolRegistry registry;
    private final ToolConfigurationStore configurationStore;

    public DefaultToolFactory(ToolRegistry registry, ToolConfigurationStore configurationStore) {
        this.registry = Objects.requireNonNull(registry);
        this.configurationStore = configurationStore;
    }

    @Override
    public Tool create(ToolId toolId) {
        return registry.find(toolId).orElseThrow(() -> new ToolNotFoundException(toolId.value()));
    }

    @Override
    public Tool create(ToolId toolId, ToolVersion version) {
        return registry
                .find(toolId, version)
                .or(() -> registry.find(toolId))
                .orElseThrow(() -> new ToolNotFoundException(toolId.value() + "@" + version));
    }

    @Override
    public Tool create(ToolId toolId, Map<String, Object> configuration) {
        Tool tool = create(toolId);
        if (configuration != null && !configuration.isEmpty() && configurationStore != null) {
            configurationStore.put(toolId, configuration);
        }
        return tool;
    }
}
