package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentStatus;
import java.time.Duration;
import java.util.Map;

/**
 * Runtime metrics sink (implementation may bridge Micrometer later).
 */
public interface AgentMetrics {

    void recordExecution(AgentId agentId, AgentStatus status, Duration duration);

    void incrementCounter(String name, Map<String, String> tags);

    long counterValue(String name);
}
