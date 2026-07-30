package com.aijobhunter.agent.runtime.infrastructure.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.aijobhunter.agent.runtime.domain.event.RuntimeEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class InMemoryEventBusTest {

    @Test
    void typedAndAllSubscriptions() {
        InMemoryEventBus bus = new InMemoryEventBus();
        List<String> typed = new ArrayList<>();
        AtomicInteger all = new AtomicInteger();
        String sub1 = bus.subscribe("t1", e -> typed.add(e.type()));
        bus.subscribeAll(e -> all.incrementAndGet());
        bus.publish(new RuntimeEvent("t1", "c", Map.of()));
        bus.publish(new RuntimeEvent("t2", "c", Map.of()));
        assertEquals(List.of("t1"), typed);
        assertEquals(2, all.get());
        bus.unsubscribe(sub1);
        bus.publish(new RuntimeEvent("t1", "c", Map.of()));
        assertEquals(1, typed.size());
    }
}
