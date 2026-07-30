package com.aijobhunter.agent.runtime.domain.event;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable runtime event for the agent event bus.
 */
public final class RuntimeEvent {

    private final String eventId;
    private final String type;
    private final String correlationId;
    private final Map<String, Object> payload;
    private final Instant occurredAt;

    public RuntimeEvent(String type, String correlationId, Map<String, Object> payload) {
        this.eventId = UUID.randomUUID().toString();
        this.type = Objects.requireNonNull(type, "type");
        this.correlationId = correlationId;
        this.payload = payload == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(payload));
        this.occurredAt = Instant.now();
    }

    public String eventId() {
        return eventId;
    }

    public String type() {
        return type;
    }

    public String correlationId() {
        return correlationId;
    }

    public Map<String, Object> payload() {
        return payload;
    }

    public Instant occurredAt() {
        return occurredAt;
    }
}
