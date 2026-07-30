package com.aijobhunter.agent.orchestrator.domain.model;

import java.util.Objects;

public final class NodeId {

    private final String value;

    private NodeId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("NodeId required");
        }
        this.value = value.trim();
    }

    public static NodeId of(String value) {
        return new NodeId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NodeId nodeId)) {
            return false;
        }
        return value.equals(nodeId.value);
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
