package com.aijobhunter.agent.tools.domain.error;

public final class ToolValidationException extends ToolException {

    public ToolValidationException(String message) {
        super("TOOL_VALIDATION", message);
    }
}
