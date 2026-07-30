package com.aijobhunter.agent.runtime.domain.tool;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

public final class ToolResult {

    private final boolean success;
    private final Object data;
    private final String errorMessage;
    private final Map<String, Object> metadata;

    private ToolResult(boolean success, Object data, String errorMessage, Map<String, Object> metadata) {
        this.success = success;
        this.data = data;
        this.errorMessage = errorMessage;
        this.metadata = metadata == null ? Map.of() : Collections.unmodifiableMap(metadata);
    }

    public static ToolResult ok(Object data) {
        return new ToolResult(true, data, null, Map.of());
    }

    public static ToolResult fail(String errorMessage) {
        return new ToolResult(false, null, errorMessage, Map.of());
    }

    public boolean success() {
        return success;
    }

    public Optional<Object> data() {
        return Optional.ofNullable(data);
    }

    public Optional<String> errorMessage() {
        return Optional.ofNullable(errorMessage);
    }

    public Map<String, Object> metadata() {
        return metadata;
    }
}
