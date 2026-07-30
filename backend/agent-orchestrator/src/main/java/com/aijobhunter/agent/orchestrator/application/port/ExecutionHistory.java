package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationResult;
import java.util.List;
import java.util.Optional;

public interface ExecutionHistory {

    void record(OrchestrationResult result);

    Optional<OrchestrationResult> find(String orchestrationId);

    List<OrchestrationResult> recent(int limit);
}
