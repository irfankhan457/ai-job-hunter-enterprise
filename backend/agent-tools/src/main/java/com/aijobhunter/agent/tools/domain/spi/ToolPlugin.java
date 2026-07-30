package com.aijobhunter.agent.tools.domain.spi;

import com.aijobhunter.agent.tools.domain.Tool;
import java.util.List;

/**
 * ServiceLoader SPI for packaging tools (including future MCP bridges) as plugins.
 */
public interface ToolPlugin {

    String pluginId();

    default String description() {
        return "";
    }

    List<Tool> tools();
}
