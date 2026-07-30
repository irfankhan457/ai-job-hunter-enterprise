package com.aijobhunter.agent.orchestrator.application.port;

import java.util.Map;

public interface OrchestratorAuditTrail {

    void info(String action, String correlationId, Map<String, Object> details);

    void error(String action, String correlationId, Map<String, Object> details, Throwable error);
}
