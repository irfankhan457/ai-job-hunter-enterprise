package com.aijobhunter.agent.tools.domain.error;

public class ToolException extends RuntimeException {

    private final String code;

    public ToolException(String code, String message) {
        super(message);
        this.code = code == null ? "TOOL_ERROR" : code;
    }

    public ToolException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code == null ? "TOOL_ERROR" : code;
    }

    public String code() {
        return code;
    }
}
