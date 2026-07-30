package com.aijobhunter.agent.tools.infrastructure.lifecycle;

import com.aijobhunter.agent.tools.application.port.ToolLifecycleManager;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolLifecycleState;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class DefaultToolLifecycleManager implements ToolLifecycleManager {

    private final ConcurrentHashMap<String, ToolLifecycleState> states = new ConcurrentHashMap<>();

    @Override
    public void onRegistered(ToolId toolId) {
        states.put(toolId.value(), ToolLifecycleState.REGISTERED);
    }

    @Override
    public void onReady(ToolId toolId) {
        states.put(toolId.value(), ToolLifecycleState.READY);
    }

    @Override
    public void onDegraded(ToolId toolId, String reason) {
        states.put(toolId.value(), ToolLifecycleState.DEGRADED);
    }

    @Override
    public void onFailed(ToolId toolId, String reason) {
        states.put(toolId.value(), ToolLifecycleState.FAILED);
    }

    @Override
    public void onStopped(ToolId toolId) {
        states.put(toolId.value(), ToolLifecycleState.STOPPED);
    }

    @Override
    public Optional<ToolLifecycleState> stateOf(ToolId toolId) {
        return Optional.ofNullable(states.get(toolId.value()));
    }
}
