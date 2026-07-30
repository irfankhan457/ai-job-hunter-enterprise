package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.ToolId;
import java.util.Map;
import java.util.Optional;

/**
 * Per-tool configuration (paths, base URLs, feature flags). No secrets hard-coded.
 */
public interface ToolConfigurationStore {

    void put(ToolId toolId, Map<String, Object> config);

    Optional<Map<String, Object>> get(ToolId toolId);

    Map<String, Object> getOrEmpty(ToolId toolId);
}
