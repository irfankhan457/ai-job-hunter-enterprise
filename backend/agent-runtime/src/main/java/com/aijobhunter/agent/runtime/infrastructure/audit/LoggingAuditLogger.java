package com.aijobhunter.agent.runtime.infrastructure.audit;

import com.aijobhunter.agent.runtime.application.port.AuditLogger;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LoggingAuditLogger implements AuditLogger {

    private static final Logger log = LoggerFactory.getLogger(LoggingAuditLogger.class);

    @Override
    public void info(String action, String correlationId, Map<String, Object> details) {
        log.info("audit action={} correlationId={} details={}", action, correlationId, details);
    }

    @Override
    public void warn(String action, String correlationId, Map<String, Object> details) {
        log.warn("audit action={} correlationId={} details={}", action, correlationId, details);
    }

    @Override
    public void error(String action, String correlationId, Map<String, Object> details, Throwable error) {
        log.error("audit action={} correlationId={} details={}", action, correlationId, details, error);
    }
}
