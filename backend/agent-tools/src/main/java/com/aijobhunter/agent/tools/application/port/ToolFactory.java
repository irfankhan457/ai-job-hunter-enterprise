package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import java.util.Map;

/**
 * Creates or resolves tool instances, optionally with configuration overrides.
 */
public interface ToolFactory {

    Tool create(ToolId toolId);

    default Tool create(ToolId toolId, ToolVersion version) {
        return create(toolId);
    }

    default Tool create(ToolId toolId, Map<String, Object> configuration) {
        return create(toolId);
    }
}
