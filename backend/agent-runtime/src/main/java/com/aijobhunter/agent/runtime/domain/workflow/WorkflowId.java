package com.aijobhunter.agent.runtime.domain.workflow;

import java.util.Objects;

public final class WorkflowId {

    private final String value;

    private WorkflowId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("WorkflowId must not be blank");
        }
        this.value = value.trim();
    }

    public static WorkflowId of(String value) {
        return new WorkflowId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WorkflowId that)) {
            return false;
        }
        return value.equals(that.value);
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
