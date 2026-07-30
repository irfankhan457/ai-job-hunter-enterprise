package com.aijobhunter.agent.runtime.application.port;

import com.aijobhunter.agent.runtime.domain.workflow.Workflow;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowResult;
import java.util.Map;

public interface WorkflowExecutor {

    WorkflowResult execute(Workflow workflow, Map<String, Object> attributes);
}
