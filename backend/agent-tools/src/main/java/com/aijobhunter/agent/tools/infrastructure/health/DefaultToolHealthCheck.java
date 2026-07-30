package com.aijobhunter.agent.tools.infrastructure.health;

import com.aijobhunter.agent.tools.application.port.ToolHealthCheck;
import com.aijobhunter.agent.tools.application.port.ToolLifecycleManager;
import com.aijobhunter.agent.tools.application.port.ToolRegistry;
import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolLifecycleState;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class DefaultToolHealthCheck implements ToolHealthCheck {

    private final ToolRegistry registry;
    private final ToolLifecycleManager lifecycleManager;

    public DefaultToolHealthCheck(ToolRegistry registry, ToolLifecycleManager lifecycleManager) {
        this.registry = Objects.requireNonNull(registry);
        this.lifecycleManager = Objects.requireNonNull(lifecycleManager);
    }

    @Override
    public HealthStatus check(ToolId toolId) {
        if (registry.find(toolId).isEmpty()) {
            return HealthStatus.down("not registered");
        }
        ToolLifecycleState state = lifecycleManager.stateOf(toolId).orElse(ToolLifecycleState.READY);
        return switch (state) {
            case READY, REGISTERED -> HealthStatus.up();
            case DEGRADED -> new HealthStatus(Status.UP, "degraded");
            case FAILED, STOPPED -> HealthStatus.down(state.name());
            case INITIALIZING -> HealthStatus.unknown();
        };
    }

    @Override
    public Map<ToolId, HealthStatus> checkAll() {
        Map<ToolId, HealthStatus> map = new LinkedHashMap<>();
        for (Tool tool : registry.list()) {
            map.put(tool.id(), check(tool.id()));
        }
        return Map.copyOf(map);
    }
}
