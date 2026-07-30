package com.aijobhunter.agent.tools.domain;

/**
 * Reusable capability invocable by agents. No AI-provider or business domain coupling.
 * External MCP connectors implement this interface (or a bridge) without changing the runtime.
 */
public interface Tool {

    ToolMetadata metadata();

    default ToolId id() {
        return metadata().id();
    }

    /**
     * Execute the tool with validated input and context.
     */
    ToolResult execute(MapLike input, ToolContext context) throws Exception;

    /**
     * Lightweight map wrapper to avoid depending on java.util in signatures alone.
     */
    @FunctionalInterface
    interface MapLike {
        Object get(String key);

        static MapLike of(java.util.Map<String, Object> map) {
            java.util.Map<String, Object> m = map == null ? java.util.Map.of() : map;
            return m::get;
        }

        default String requireString(String key) {
            Object v = get(key);
            if (v == null) {
                throw new com.aijobhunter.agent.tools.domain.error.ToolValidationException(
                        "Missing required argument: " + key);
            }
            return String.valueOf(v);
        }

        default String optionalString(String key, String defaultValue) {
            Object v = get(key);
            return v == null ? defaultValue : String.valueOf(v);
        }
    }
}
