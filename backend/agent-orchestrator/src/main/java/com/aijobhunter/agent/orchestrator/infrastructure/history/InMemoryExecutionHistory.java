package com.aijobhunter.agent.orchestrator.infrastructure.history;

import com.aijobhunter.agent.orchestrator.application.port.ExecutionHistory;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationResult;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryExecutionHistory implements ExecutionHistory {

    private final ConcurrentHashMap<String, OrchestrationResult> byId = new ConcurrentHashMap<>();
    private final Deque<String> order = new ArrayDeque<>();
    private final int maxEntries;

    public InMemoryExecutionHistory() {
        this(500);
    }

    public InMemoryExecutionHistory(int maxEntries) {
        this.maxEntries = Math.max(10, maxEntries);
    }

    @Override
    public synchronized void record(OrchestrationResult result) {
        byId.put(result.orchestrationId(), result);
        order.addFirst(result.orchestrationId());
        while (order.size() > maxEntries) {
            String old = order.removeLast();
            byId.remove(old);
        }
    }

    @Override
    public Optional<OrchestrationResult> find(String orchestrationId) {
        return Optional.ofNullable(byId.get(orchestrationId));
    }

    @Override
    public synchronized List<OrchestrationResult> recent(int limit) {
        int n = Math.max(0, limit);
        List<OrchestrationResult> list = new ArrayList<>();
        for (String id : order) {
            if (list.size() >= n) {
                break;
            }
            OrchestrationResult r = byId.get(id);
            if (r != null) {
                list.add(r);
            }
        }
        return List.copyOf(list);
    }
}
