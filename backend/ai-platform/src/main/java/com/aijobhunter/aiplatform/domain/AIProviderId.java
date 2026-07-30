package com.aijobhunter.aiplatform.domain;

import java.util.Locale;
import java.util.Objects;

public final class AIProviderId {

    private final String value;

    private AIProviderId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("provider id required");
        }
        this.value = value.trim().toLowerCase(Locale.ROOT);
    }

    public static AIProviderId of(String value) {
        return new AIProviderId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof AIProviderId that && value.equals(that.value);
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
