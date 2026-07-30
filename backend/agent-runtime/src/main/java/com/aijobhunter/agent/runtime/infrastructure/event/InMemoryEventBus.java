package com.aijobhunter.agent.runtime.infrastructure.event;

import com.aijobhunter.agent.runtime.application.port.EventBus;
import com.aijobhunter.agent.runtime.domain.event.RuntimeEvent;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Thread-safe in-process event bus. Suitable for runtime wiring tests and single-node deployments.
 */
public final class InMemoryEventBus implements EventBus {

    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Consumer<RuntimeEvent>>> byType =
            new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<Consumer<RuntimeEvent>> all = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<String, Subscription> subscriptions = new ConcurrentHashMap<>();

    @Override
    public void publish(RuntimeEvent event) {
        Objects.requireNonNull(event, "event");
        List<Consumer<RuntimeEvent>> typed = byType.getOrDefault(event.type(), new CopyOnWriteArrayList<>());
        for (Consumer<RuntimeEvent> handler : typed) {
            safe(handler, event);
        }
        for (Consumer<RuntimeEvent> handler : all) {
            safe(handler, event);
        }
    }

    @Override
    public String subscribe(String eventType, Consumer<RuntimeEvent> handler) {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(handler, "handler");
        String id = UUID.randomUUID().toString();
        byType.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(handler);
        subscriptions.put(id, new Subscription(eventType, handler, false));
        return id;
    }

    @Override
    public String subscribeAll(Consumer<RuntimeEvent> handler) {
        Objects.requireNonNull(handler, "handler");
        String id = UUID.randomUUID().toString();
        all.add(handler);
        subscriptions.put(id, new Subscription(null, handler, true));
        return id;
    }

    @Override
    public void unsubscribe(String subscriptionId) {
        Subscription sub = subscriptions.remove(subscriptionId);
        if (sub == null) {
            return;
        }
        if (sub.all) {
            all.remove(sub.handler);
        } else {
            CopyOnWriteArrayList<Consumer<RuntimeEvent>> list = byType.get(sub.eventType);
            if (list != null) {
                list.remove(sub.handler);
            }
        }
    }

    private static void safe(Consumer<RuntimeEvent> handler, RuntimeEvent event) {
        try {
            handler.accept(event);
        } catch (RuntimeException ignored) {
            // isolate subscriber failures
        }
    }

    private record Subscription(String eventType, Consumer<RuntimeEvent> handler, boolean all) {
    }
}
