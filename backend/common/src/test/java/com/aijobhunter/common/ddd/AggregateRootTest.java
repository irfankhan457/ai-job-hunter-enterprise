package com.aijobhunter.common.ddd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class AggregateRootTest {

    static final class SampleEvent extends AbstractDomainEvent {
    }

    static final class SampleAggregate extends AggregateRoot {
        void raise() {
            registerEvent(new SampleEvent());
        }
    }

    @Test
    void pullClearsEvents() {
        SampleAggregate aggregate = new SampleAggregate();
        aggregate.raise();
        aggregate.raise();
        List<DomainEvent> first = aggregate.pullDomainEvents();
        assertEquals(2, first.size());
        assertTrue(aggregate.pullDomainEvents().isEmpty());
    }
}
