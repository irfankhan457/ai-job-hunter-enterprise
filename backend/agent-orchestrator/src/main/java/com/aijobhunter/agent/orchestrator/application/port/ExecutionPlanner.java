package com.aijobhunter.agent.orchestrator.application.port;

import com.aijobhunter.agent.orchestrator.domain.model.AgentGraph;
import com.aijobhunter.agent.orchestrator.domain.model.OrchestrationPlan;

/**
 * Builds an executable agent graph from a plan.
 */
public interface ExecutionPlanner {

    AgentGraph plan(OrchestrationPlan plan);
}
