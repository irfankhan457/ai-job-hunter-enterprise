package com.aijobhunter.agent.tools.application.port;

import java.util.Map;

public interface ToolAudit {

    void info(String action, String correlationId, Map<String, Object> details);

    void error(String action, String correlationId, Map<String, Object> details, Throwable error);
}
