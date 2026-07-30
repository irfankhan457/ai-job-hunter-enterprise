package com.aijobhunter.agent.orchestrator.domain.model;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable multi-agent plan (no business semantics).
 */
public final class OrchestrationPlan {

    private final String planId;
    private final String name;
    private final OrchestrationMode mode;
    private final List<OrchestrationNode> nodes;
    private final Duration globalTimeout;

    private OrchestrationPlan(Builder b) {
        this.planId = b.planId == null ? UUID.randomUUID().toString() : b.planId;
        this.name = b.name == null ? planId : b.name;
        this.mode = b.mode == null ? OrchestrationMode.DAG : b.mode;
        this.nodes = List.copyOf(Objects.requireNonNull(b.nodes, "nodes"));
        this.globalTimeout = b.globalTimeout;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String planId() {
        return planId;
    }

    public String name() {
        return name;
    }

    public OrchestrationMode mode() {
        return mode;
    }

    public List<OrchestrationNode> nodes() {
        return Collections.unmodifiableList(nodes);
    }

    public Duration globalTimeout() {
        return globalTimeout;
    }

    public static final class Builder {
        private String planId;
        private String name;
        private OrchestrationMode mode;
        private List<OrchestrationNode> nodes;
        private Duration globalTimeout;

        public Builder planId(String planId) {
            this.planId = planId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder mode(OrchestrationMode mode) {
            this.mode = mode;
            return this;
        }

        public Builder nodes(List<OrchestrationNode> nodes) {
            this.nodes = nodes;
            return this;
        }

        public Builder globalTimeout(Duration globalTimeout) {
            this.globalTimeout = globalTimeout;
            return this;
        }

        public OrchestrationPlan build() {
            return new OrchestrationPlan(this);
        }
    }
}
