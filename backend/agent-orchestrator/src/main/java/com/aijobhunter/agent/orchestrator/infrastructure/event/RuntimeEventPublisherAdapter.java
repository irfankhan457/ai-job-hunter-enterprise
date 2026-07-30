package com.aijobhunter.agent.orchestrator.infrastructure.event;

import com.aijobhunter.agent.orchestrator.application.port.OrchestratorEventPublisher;
import com.aijobhunter.agent.runtime.application.port.EventBus;
import com.aijobhunter.agent.runtime.domain.event.RuntimeEvent;
import java.util.Map;
import java.util.Objects;

/**
 * Bridges orchestrator events to the agent-runtime {@link EventBus} without modifying the runtime.
 */
public final class RuntimeEventPublisherAdapter implements OrchestratorEventPublisher {

    private final EventBus eventBus;

    public RuntimeEventPublisherAdapter(EventBus eventBus) {
        this.eventBus = Objects.requireNonNull(eventBus);
    }

    @Override
    public void publish(String type, String correlationId, Map<String, Object> payload) {
        eventBus.publish(new RuntimeEvent(type, correlationId, payload));
    }
}
