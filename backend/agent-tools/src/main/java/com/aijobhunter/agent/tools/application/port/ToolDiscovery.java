package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.Tool;
import java.util.List;

public interface ToolDiscovery {

    List<Tool> discover();
}
