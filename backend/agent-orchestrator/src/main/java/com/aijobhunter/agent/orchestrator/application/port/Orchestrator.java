package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationRequest;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationResult;
import java.util.concurrent.CompletableFuture;

/**
 * Entry port for multi-agent orchestration.
 */
public interface Orchestrator {

    OrchestrationResult orchestrate(OrchestrationRequest request);

    CompletableFuture<OrchestrationResult> orchestrateAsync(OrchestrationRequest request);
}
