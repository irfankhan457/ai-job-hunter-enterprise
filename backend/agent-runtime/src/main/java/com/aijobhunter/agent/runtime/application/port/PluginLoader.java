package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.spi.AgentPlugin;
import java.util.List;

/**
 * Loads {@link AgentPlugin} implementations (e.g. ServiceLoader SPI).
 */
public interface PluginLoader {

    List<AgentPlugin> loadPlugins();
}
