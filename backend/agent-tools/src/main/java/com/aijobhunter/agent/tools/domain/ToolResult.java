package com.aijobhunter.agent.tools.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class ToolResult {

    private final boolean success;
    private final Object data;
    private final String errorCode;
    private final String errorMessage;
    private final Map<String, Object> metadata;
    private final Instant completedAt;

    private ToolResult(
            boolean success,
            Object data,
            String errorCode,
            String errorMessage,
            Map<String, Object> metadata,
            Instant completedAt) {
        this.success = success;
        this.data = data;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.metadata = metadata == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(metadata));
        this.completedAt = completedAt == null ? Instant.now() : completedAt;
    }

    public static ToolResult ok(Object data) {
        return new ToolResult(true, data, null, null, Map.of(), Instant.now());
    }

    public static ToolResult ok(Object data, Map<String, Object> metadata) {
        return new ToolResult(true, data, null, null, metadata, Instant.now());
    }

    public static ToolResult fail(String errorCode, String errorMessage) {
        return new ToolResult(false, null, errorCode, errorMessage, Map.of(), Instant.now());
    }

    public boolean success() {
        return success;
    }

    public Optional<Object> data() {
        return Optional.ofNullable(data);
    }

    public Optional<String> errorCode() {
        return Optional.ofNullable(errorCode);
    }

    public Optional<String> errorMessage() {
        return Optional.ofNullable(errorMessage);
    }

    public Map<String, Object> metadata() {
        return metadata;
    }

    public Instant completedAt() {
        return completedAt;
    }
}
