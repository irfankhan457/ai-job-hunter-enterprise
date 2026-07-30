package com.aijobhunter.agent.runtime.application.port;

import java.util.Map;

/**
 * Structured audit trail for agent runtime operations.
 */
public interface AuditLogger {

    void info(String action, String correlationId, Map<String, Object> details);

    void warn(String action, String correlationId, Map<String, Object> details);

    void error(String action, String correlationId, Map<String, Object> details, Throwable error);
}
