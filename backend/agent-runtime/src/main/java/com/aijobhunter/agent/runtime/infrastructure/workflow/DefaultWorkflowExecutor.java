package com.aijobhunter.agent.runtime.infrastructure.workflow;

import com.aijobhunter.agent.runtime.application.port.AgentExecutionEngine;
import com.aijobhunter.agent.runtime.application.port.EventBus;
import com.aijobhunter.agent.runtime.application.port.WorkflowExecutor;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import com.aijobhunter.agent.runtime.domain.event.AgentEventTypes;
import com.aijobhunter.agent.runtime.domain.event.RuntimeEvent;
import com.aijobhunter.agent.runtime.domain.workflow.Workflow;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowResult;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowStep;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class DefaultWorkflowExecutor implements WorkflowExecutor {

    private final AgentExecutionEngine executionEngine;
    private final EventBus eventBus;

    public DefaultWorkflowExecutor(AgentExecutionEngine executionEngine, EventBus eventBus) {
        this.executionEngine = Objects.requireNonNull(executionEngine);
        this.eventBus = eventBus;
    }

    @Override
    public WorkflowResult execute(Workflow workflow, Map<String, Object> attributes) {
        Objects.requireNonNull(workflow, "workflow");
        Map<String, Object> attrs = attributes == null ? new HashMap<>() : new HashMap<>(attributes);
        String correlationId = UUID.randomUUID().toString();
        publish(AgentEventTypes.WORKFLOW_STARTED, correlationId, Map.of("workflowId", workflow.id().value()));

        List<AgentResult> stepResults = new ArrayList<>();
        for (WorkflowStep step : workflow.steps()) {
            Map<String, Object> stepAttrs = new HashMap<>(attrs);
            stepAttrs.put("workflowStep", step.name());
            stepAttrs.put("workflowId", workflow.id().value());
            AgentResult result = executionEngine.executeById(step.agentId(), stepAttrs);
            stepResults.add(result);
            if (!result.isSuccess() && !step.continueOnFailure()) {
                WorkflowResult failed =
                        WorkflowResult.failed(workflow.id(), stepResults, "Step failed: " + step.name());
                publish(
                        AgentEventTypes.WORKFLOW_COMPLETED,
                        correlationId,
                        Map.of("workflowId", workflow.id().value(), "success", false));
                return failed;
            }
            result.output().ifPresent(out -> attrs.put("lastOutput", out));
        }

        WorkflowResult ok = WorkflowResult.ok(workflow.id(), stepResults);
        publish(
                AgentEventTypes.WORKFLOW_COMPLETED,
                correlationId,
                Map.of("workflowId", workflow.id().value(), "success", true));
        return ok;
    }

    private void publish(String type, String correlationId, Map<String, Object> payload) {
        if (eventBus != null) {
            eventBus.publish(new RuntimeEvent(type, correlationId, payload));
        }
    }
}
