package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.event.RuntimeEvent;
import java.util.function.Consumer;

/**
 * Lightweight event bus abstraction (not a full messaging product).
 */
public interface EventBus {

    void publish(RuntimeEvent event);

    /**
     * Subscribe to events of a given type. Returns a subscription id for unsubscribe.
     */
    String subscribe(String eventType, Consumer<RuntimeEvent> handler);

    /**
     * Subscribe to all events.
     */
    String subscribeAll(Consumer<RuntimeEvent> handler);

    void unsubscribe(String subscriptionId);
}
