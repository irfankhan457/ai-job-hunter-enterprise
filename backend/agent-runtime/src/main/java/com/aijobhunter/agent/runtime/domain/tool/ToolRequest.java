package com.aijobhunter.agent.runtime.domain.tool;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public final class ToolRequest {

    private final ToolId toolId;
    private final Map<String, Object> arguments;
    private final String correlationId;

    public ToolRequest(ToolId toolId, Map<String, Object> arguments, String correlationId) {
        this.toolId = Objects.requireNonNull(toolId, "toolId");
        this.arguments = arguments == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(arguments));
        this.correlationId = correlationId;
    }

    public static ToolRequest of(ToolId toolId, Map<String, Object> arguments) {
        return new ToolRequest(toolId, arguments, null);
    }

    public ToolId toolId() {
        return toolId;
    }

    public Map<String, Object> arguments() {
        return arguments;
    }

    public String correlationId() {
        return correlationId;
    }
}
