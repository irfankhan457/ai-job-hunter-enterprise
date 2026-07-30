package com.aijobhunter.agent.orchestrator.application.port;

import java.util.Map;

/**
 * Publishes orchestration lifecycle events (typically bridges to runtime EventBus).
 */
public interface OrchestratorEventPublisher {

    void publish(String type, String correlationId, Map<String, Object> payload);
}
