package com.aijobhunter.agent.tools.domain.error;

public final class ToolNotFoundException extends ToolException {

    public ToolNotFoundException(String toolId) {
        super("TOOL_NOT_FOUND", "Tool not found: " + toolId);
    }
}
