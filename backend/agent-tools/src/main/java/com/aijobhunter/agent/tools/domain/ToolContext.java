package com.aijobhunter.agent.tools.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Immutable invocation context for a tool call.
 */
public final class ToolContext {

    private final String invocationId;
    private final String correlationId;
    private final String callerId;
    private final Set<String> grantedScopes;
    private final Map<String, Object> attributes;
    private final Map<String, Object> configuration;
    private final Instant startedAt;

    private ToolContext(Builder b) {
        this.invocationId = b.invocationId == null ? UUID.randomUUID().toString() : b.invocationId;
        this.correlationId = b.correlationId == null ? UUID.randomUUID().toString() : b.correlationId;
        this.callerId = b.callerId;
        this.grantedScopes =
                b.grantedScopes == null ? Set.of() : Collections.unmodifiableSet(Set.copyOf(b.grantedScopes));
        this.attributes =
                b.attributes == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(b.attributes));
        this.configuration =
                b.configuration == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(b.configuration));
        this.startedAt = b.startedAt == null ? Instant.now() : b.startedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String invocationId() {
        return invocationId;
    }

    public String correlationId() {
        return correlationId;
    }

    public Optional<String> callerId() {
        return Optional.ofNullable(callerId);
    }

    public Set<String> grantedScopes() {
        return grantedScopes;
    }

    public Map<String, Object> attributes() {
        return attributes;
    }

    public Map<String, Object> configuration() {
        return configuration;
    }

    public Instant startedAt() {
        return startedAt;
    }

    public static final class Builder {
        private String invocationId;
        private String correlationId;
        private String callerId;
        private Set<String> grantedScopes;
        private Map<String, Object> attributes;
        private Map<String, Object> configuration;
        private Instant startedAt;

        public Builder invocationId(String invocationId) {
            this.invocationId = invocationId;
            return this;
        }

        public Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public Builder callerId(String callerId) {
            this.callerId = callerId;
            return this;
        }

        public Builder grantedScopes(Set<String> grantedScopes) {
            this.grantedScopes = grantedScopes;
            return this;
        }

        public Builder attributes(Map<String, Object> attributes) {
            this.attributes = attributes;
            return this;
        }

        public Builder configuration(Map<String, Object> configuration) {
            this.configuration = configuration;
            return this;
        }

        public Builder startedAt(Instant startedAt) {
            this.startedAt = startedAt;
            return this;
        }

        public ToolContext build() {
            return new ToolContext(this);
        }
    }
}
