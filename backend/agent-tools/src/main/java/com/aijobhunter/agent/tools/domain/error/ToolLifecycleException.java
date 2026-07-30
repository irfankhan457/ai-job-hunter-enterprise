package com.aijobhunter.agent.tools.domain.error;

public final class ToolLifecycleException extends ToolException {

    public ToolLifecycleException(String message) {
        super("TOOL_LIFECYCLE", message);
    }

    public ToolLifecycleException(String message, Throwable cause) {
        super("TOOL_LIFECYCLE", message, cause);
    }
}
