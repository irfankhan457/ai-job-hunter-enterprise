package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.ToolId;
import java.time.Duration;
import java.util.Map;

public interface ToolMetrics {

    void recordInvocation(ToolId toolId, boolean success, Duration duration);

    void increment(String name, Map<String, String> tags);

    long counter(String name);
}
