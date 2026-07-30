package com.aijobhunter.agent.tools.infrastructure.audit;

import com.aijobhunter.agent.tools.application.port.ToolAudit;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LoggingToolAudit implements ToolAudit {

    private static final Logger log = LoggerFactory.getLogger(LoggingToolAudit.class);

    @Override
    public void info(String action, String correlationId, Map<String, Object> details) {
        log.info("tool-audit action={} correlationId={} details={}", action, correlationId, details);
    }

    @Override
    public void error(String action, String correlationId, Map<String, Object> details, Throwable error) {
        log.error("tool-audit action={} correlationId={} details={}", action, correlationId, details, error);
    }
}
