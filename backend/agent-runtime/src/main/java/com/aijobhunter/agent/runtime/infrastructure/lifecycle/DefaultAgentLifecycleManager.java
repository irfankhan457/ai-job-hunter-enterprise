package com.aijobhunter.agent.runtime.infrastructure.lifecycle;

import com.aijobhunter.agent.runtime.application.port.AgentLifecycleManager;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentStatus;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class DefaultAgentLifecycleManager implements AgentLifecycleManager {

    private final ConcurrentHashMap<String, AgentStatus> statuses = new ConcurrentHashMap<>();

    @Override
    public void onCreated(String executionId, AgentId agentId) {
        statuses.put(executionId, AgentStatus.CREATED);
    }

    @Override
    public void onRunning(String executionId) {
        statuses.put(executionId, AgentStatus.RUNNING);
    }

    @Override
    public void onTerminal(String executionId, AgentStatus status) {
        statuses.put(executionId, status);
    }

    @Override
    public Optional<AgentStatus> statusOf(String executionId) {
        return Optional.ofNullable(statuses.get(executionId));
    }

    @Override
    public void clear(String executionId) {
        statuses.remove(executionId);
    }
}
