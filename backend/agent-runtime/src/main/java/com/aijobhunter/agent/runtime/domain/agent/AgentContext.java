package com.aijobhunter.agent.runtime.domain.agent;

import com.aijobhunter.agent.runtime.application.port.AuditLogger;
import com.aijobhunter.agent.runtime.application.port.EventBus;
import com.aijobhunter.agent.runtime.application.port.ToolRegistry;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Immutable execution context supplied to an agent for a single run.
 */
public final class AgentContext {

    private final String executionId;
    private final AgentId agentId;
    private final String correlationId;
    private final Map<String, Object> attributes;
    private final AgentMemory memory;
    private final ToolRegistry tools;
    private final EventBus eventBus;
    private final AuditLogger auditLogger;
    private final Instant startedAt;
    private final AtomicBoolean cancelled;

    private AgentContext(Builder builder) {
        this.executionId = builder.executionId;
        this.agentId = Objects.requireNonNull(builder.agentId, "agentId");
        this.correlationId = builder.correlationId == null ? UUID.randomUUID().toString() : builder.correlationId;
        this.attributes = Collections.unmodifiableMap(
                builder.attributes == null ? Map.of() : Map.copyOf(builder.attributes));
        this.memory = Objects.requireNonNull(builder.memory, "memory");
        this.tools = builder.tools;
        this.eventBus = builder.eventBus;
        this.auditLogger = builder.auditLogger;
        this.startedAt = builder.startedAt == null ? Instant.now() : builder.startedAt;
        this.cancelled = new AtomicBoolean(false);
    }

    public static Builder builder(AgentId agentId) {
        return new Builder(agentId);
    }

    public String executionId() {
        return executionId;
    }

    public AgentId agentId() {
        return agentId;
    }

    public String correlationId() {
        return correlationId;
    }

    public Map<String, Object> attributes() {
        return attributes;
    }

    public Optional<Object> attribute(String key) {
        return Optional.ofNullable(attributes.get(key));
    }

    public AgentMemory memory() {
        return memory;
    }

    public Optional<ToolRegistry> tools() {
        return Optional.ofNullable(tools);
    }

    public Optional<EventBus> eventBus() {
        return Optional.ofNullable(eventBus);
    }

    public Optional<AuditLogger> auditLogger() {
        return Optional.ofNullable(auditLogger);
    }

    public Instant startedAt() {
        return startedAt;
    }

    public boolean isCancelled() {
        return cancelled.get();
    }

    public void cancel() {
        cancelled.set(true);
    }

    public static final class Builder {
        private final AgentId agentId;
        private String executionId = UUID.randomUUID().toString();
        private String correlationId;
        private Map<String, Object> attributes;
        private AgentMemory memory;
        private ToolRegistry tools;
        private EventBus eventBus;
        private AuditLogger auditLogger;
        private Instant startedAt;

        private Builder(AgentId agentId) {
            this.agentId = agentId;
        }

        public Builder executionId(String executionId) {
            this.executionId = executionId;
            return this;
        }

        public Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public Builder attributes(Map<String, Object> attributes) {
            this.attributes = attributes;
            return this;
        }

        public Builder memory(AgentMemory memory) {
            this.memory = memory;
            return this;
        }

        public Builder tools(ToolRegistry tools) {
            this.tools = tools;
            return this;
        }

        public Builder eventBus(EventBus eventBus) {
            this.eventBus = eventBus;
            return this;
        }

        public Builder auditLogger(AuditLogger auditLogger) {
            this.auditLogger = auditLogger;
            return this;
        }

        public Builder startedAt(Instant startedAt) {
            this.startedAt = startedAt;
            return this;
        }

        public AgentContext build() {
            if (memory == null) {
                throw new IllegalStateException("AgentContext requires memory");
            }
            return new AgentContext(this);
        }
    }
}
