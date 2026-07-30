package com.aijobhunter.agent.runtime.domain.tool;

/**
 * Outbound capability callable by agents. No AI-provider or business domain coupling.
 */
public interface Tool {

    ToolId id();

    String name();

    default String description() {
        return "";
    }

    ToolResult invoke(ToolRequest request) throws Exception;
}
