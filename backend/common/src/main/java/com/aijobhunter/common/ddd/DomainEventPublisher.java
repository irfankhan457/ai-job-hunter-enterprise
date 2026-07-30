package com.aijobhunter.common.ddd;

import java.util.Collection;

/**
 * Outbound port for publishing domain events to the application runtime.
 * Hexagonal: domain/application raise events; infrastructure delivers them.
 */
public interface DomainEventPublisher {

    void publish(DomainEvent event);

    default void publishAll(Collection<? extends DomainEvent> events) {
        if (events == null) {
            return;
        }
        for (DomainEvent event : events) {
            publish(event);
        }
    }
}
