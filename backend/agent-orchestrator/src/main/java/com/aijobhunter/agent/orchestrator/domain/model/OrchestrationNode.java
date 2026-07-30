package com.aijobhunter.agent.orchestrator.domain.model;

import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import java.time.Duration;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * A single node in an orchestration plan (maps to one agent type).
 */
public final class OrchestrationNode {

    private final NodeId id;
    private final AgentId agentId;
    private final Set<NodeId> dependsOn;
    private final boolean optional;
    private final Duration timeout;
    private final String conditionKey;
    private final Object conditionEquals;
    private final AgentId compensationAgentId;

    private OrchestrationNode(Builder b) {
        this.id = Objects.requireNonNull(b.id, "id");
        this.agentId = Objects.requireNonNull(b.agentId, "agentId");
        this.dependsOn = b.dependsOn == null ? Set.of() : Set.copyOf(b.dependsOn);
        this.optional = b.optional;
        this.timeout = b.timeout;
        this.conditionKey = b.conditionKey;
        this.conditionEquals = b.conditionEquals;
        this.compensationAgentId = b.compensationAgentId;
    }

    public static Builder builder(NodeId id, AgentId agentId) {
        return new Builder(id, agentId);
    }

    public NodeId id() {
        return id;
    }

    public AgentId agentId() {
        return agentId;
    }

    public Set<NodeId> dependsOn() {
        return Collections.unmodifiableSet(dependsOn);
    }

    public boolean optional() {
        return optional;
    }

    public Optional<Duration> timeout() {
        return Optional.ofNullable(timeout);
    }

    public Optional<String> conditionKey() {
        return Optional.ofNullable(conditionKey);
    }

    public Optional<Object> conditionEquals() {
        return Optional.ofNullable(conditionEquals);
    }

    public Optional<AgentId> compensationAgentId() {
        return Optional.ofNullable(compensationAgentId);
    }

    public static final class Builder {
        private final NodeId id;
        private final AgentId agentId;
        private Set<NodeId> dependsOn;
        private boolean optional;
        private Duration timeout;
        private String conditionKey;
        private Object conditionEquals;
        private AgentId compensationAgentId;

        private Builder(NodeId id, AgentId agentId) {
            this.id = id;
            this.agentId = agentId;
        }

        public Builder dependsOn(Set<NodeId> dependsOn) {
            this.dependsOn = dependsOn;
            return this;
        }

        public Builder optional(boolean optional) {
            this.optional = optional;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public Builder condition(String key, Object equals) {
            this.conditionKey = key;
            this.conditionEquals = equals;
            return this;
        }

        public Builder compensationAgentId(AgentId compensationAgentId) {
            this.compensationAgentId = compensationAgentId;
            return this;
        }

        public OrchestrationNode build() {
            return new OrchestrationNode(this);
        }
    }
}
