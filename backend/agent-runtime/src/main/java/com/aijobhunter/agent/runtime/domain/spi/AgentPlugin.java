package com.aijobhunter.agent.runtime.domain.spi;

import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.tool.Tool;
import java.util.List;

/**
 * Service Provider Interface for packaging agents and tools as plugins.
 * Loaded via {@link java.util.ServiceLoader} or Spring bean discovery.
 */
public interface AgentPlugin {

    /**
     * Unique plugin identifier.
     */
    String pluginId();

    default String description() {
        return "";
    }

    /**
     * Agents contributed by this plugin (type registrations).
     */
    List<Agent> agents();

    /**
     * Tools contributed by this plugin.
     */
    default List<Tool> tools() {
        return List.of();
    }
}
