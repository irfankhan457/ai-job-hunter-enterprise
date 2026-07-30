package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import java.util.List;
import java.util.Set;

public interface ToolCapabilityDiscovery {

    Set<String> allCapabilities();

    List<ToolMetadata> findByCapability(String capability);

    List<ToolMetadata> findByCategory(ToolCategory category);

    List<ToolMetadata> catalog();
}
