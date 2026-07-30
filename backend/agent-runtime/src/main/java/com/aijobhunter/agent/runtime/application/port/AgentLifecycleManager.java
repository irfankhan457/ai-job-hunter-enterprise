package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentStatus;
import java.util.Optional;

/**
 * Tracks execution lifecycle state in a thread-safe manner.
 */
public interface AgentLifecycleManager {

    void onCreated(String executionId, AgentId agentId);

    void onRunning(String executionId);

    void onTerminal(String executionId, AgentStatus status);

    Optional<AgentStatus> statusOf(String executionId);

    void clear(String executionId);
}
