package com.aijobhunter.agent.tools.domain.error;

public final class ToolExecutionException extends ToolException {

    public ToolExecutionException(String message) {
        super("TOOL_EXECUTION", message);
    }

    public ToolExecutionException(String message, Throwable cause) {
        super("TOOL_EXECUTION", message, cause);
    }
}
