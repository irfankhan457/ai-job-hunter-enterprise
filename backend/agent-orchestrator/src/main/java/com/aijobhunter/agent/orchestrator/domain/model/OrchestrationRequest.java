package com.aijobhunter.agent.orchestrator.domain.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class OrchestrationRequest {

    private final String orchestrationId;
    private final OrchestrationPlan plan;
    private final Map<String, Object> initialAttributes;
    private final String correlationId;

    public OrchestrationRequest(OrchestrationPlan plan, Map<String, Object> initialAttributes, String correlationId) {
        this.orchestrationId = UUID.randomUUID().toString();
        this.plan = Objects.requireNonNull(plan, "plan");
        this.initialAttributes =
                initialAttributes == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(initialAttributes));
        this.correlationId = correlationId == null ? UUID.randomUUID().toString() : correlationId;
    }

    public static OrchestrationRequest of(OrchestrationPlan plan, Map<String, Object> attrs) {
        return new OrchestrationRequest(plan, attrs, null);
    }

    public String orchestrationId() {
        return orchestrationId;
    }

    public OrchestrationPlan plan() {
        return plan;
    }

    public Map<String, Object> initialAttributes() {
        return initialAttributes;
    }

    public String correlationId() {
        return correlationId;
    }
}
