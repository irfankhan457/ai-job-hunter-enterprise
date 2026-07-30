package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.tool.Tool;
import com.aijobhunter.agent.runtime.domain.tool.ToolId;
import java.util.Collection;
import java.util.Optional;

public interface ToolRegistry {

    void register(Tool tool);

    void unregister(ToolId toolId);

    Optional<Tool> find(ToolId toolId);

    Collection<Tool> list();
}
