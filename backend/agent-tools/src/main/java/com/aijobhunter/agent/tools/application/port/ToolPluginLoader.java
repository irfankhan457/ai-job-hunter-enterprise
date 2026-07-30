package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.spi.ToolPlugin;
import java.util.List;

public interface ToolPluginLoader {

    List<ToolPlugin> loadPlugins();
}
