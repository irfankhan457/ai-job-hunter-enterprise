package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.AgentGraph;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationNode;
import java.util.List;

/**
 * Builds a leveled DAG suitable for parallel waves.
 */
public interface AgentGraphBuilder {

    AgentGraph build(List<OrchestrationNode> nodes);
}
