package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.tool.Tool;
import java.util.List;

/**
 * Discovers tools from plugins, classpath, or configuration.
 */
public interface ToolDiscovery {

    List<Tool> discover();
}
