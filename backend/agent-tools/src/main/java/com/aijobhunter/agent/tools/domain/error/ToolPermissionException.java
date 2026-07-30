package com.aijobhunter.agent.tools.domain.error;

public final class ToolPermissionException extends ToolException {

    public ToolPermissionException(String message) {
        super("TOOL_PERMISSION", message);
    }
}
