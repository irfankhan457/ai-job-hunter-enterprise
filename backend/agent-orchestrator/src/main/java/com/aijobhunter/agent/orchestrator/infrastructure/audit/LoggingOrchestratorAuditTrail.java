package com.aijobhunter.agent.orchestrator.infrastructure.audit;

import com.aijobhunter.agent.orchestrator.application.port.OrchestratorAuditTrail;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LoggingOrchestratorAuditTrail implements OrchestratorAuditTrail {

    private static final Logger log = LoggerFactory.getLogger(LoggingOrchestratorAuditTrail.class);

    @Override
    public void info(String action, String correlationId, Map<String, Object> details) {
        log.info("orch-audit action={} correlationId={} details={}", action, correlationId, details);
    }

    @Override
    public void error(String action, String correlationId, Map<String, Object> details, Throwable error) {
        log.error("orch-audit action={} correlationId={} details={}", action, correlationId, details, error);
    }
}
