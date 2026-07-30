package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolResult;
import java.util.Map;

public interface ToolExecutor {

    ToolResult execute(Tool tool, Map<String, Object> input, ToolContext context);

    ToolResult execute(ToolId toolId, Map<String, Object> input, ToolContext context);
}
