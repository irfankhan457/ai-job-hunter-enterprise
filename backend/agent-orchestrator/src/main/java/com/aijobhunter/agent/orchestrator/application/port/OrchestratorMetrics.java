package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationStatus;
import java.time.Duration;
import java.util.Map;

public interface OrchestratorMetrics {

    void recordOrchestration(String planId, OrchestrationStatus status, Duration duration);

    void increment(String name, Map<String, String> tags);

    long counter(String name);
}
