package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ToolRegistry {

    void register(Tool tool);

    void unregister(ToolId toolId);

    Optional<Tool> find(ToolId toolId);

    /**
     * Find exact id + version.
     */
    Optional<Tool> find(ToolId toolId, ToolVersion version);

    Collection<Tool> list();

    List<ToolMetadata> listMetadata();

    List<Tool> findByCategory(ToolCategory category);

    List<Tool> findByCapability(String capability);
}
