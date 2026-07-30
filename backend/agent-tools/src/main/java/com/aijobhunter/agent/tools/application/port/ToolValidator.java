package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolContext;
import java.util.Map;

public interface ToolValidator {

    /**
     * Validate permissions and required inputs before execution.
     * @throws com.aijobhunter.agent.tools.domain.error.ToolException on failure
     */
    void validate(Tool tool, Map<String, Object> input, ToolContext context);
}
