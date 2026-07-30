package com.aijobhunter.common.ddd;

import java.time.Instant;
import java.util.UUID;

/**
 * Marker for domain events raised by aggregates (DDD).
 * Published after successful transaction commit via {@link DomainEventPublisher}.
 */
public interface DomainEvent {

    UUID eventId();

    Instant occurredAt();

    String eventType();
}
