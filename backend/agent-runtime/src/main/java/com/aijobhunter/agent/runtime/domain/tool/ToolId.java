package com.aijobhunter.agent.runtime.domain.tool;

import java.util.Objects;

public final class ToolId {

    private final String value;

    private ToolId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ToolId must not be blank");
        }
        this.value = value.trim();
    }

    public static ToolId of(String value) {
        return new ToolId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ToolId toolId)) {
            return false;
        }
        return value.equals(toolId.value);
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
