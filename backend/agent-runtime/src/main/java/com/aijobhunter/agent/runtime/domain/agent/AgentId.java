package com.aijobhunter.agent.runtime.domain.agent;

import java.util.Objects;
import java.util.UUID;

/**
 * Stable identity for an agent type or instance.
 */
public final class AgentId {

    private final String value;

    private AgentId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("AgentId must not be blank");
        }
        this.value = value.trim();
    }

    public static AgentId of(String value) {
        return new AgentId(value);
    }

    public static AgentId random() {
        return new AgentId(UUID.randomUUID().toString());
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AgentId agentId)) {
            return false;
        }
        return value.equals(agentId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
