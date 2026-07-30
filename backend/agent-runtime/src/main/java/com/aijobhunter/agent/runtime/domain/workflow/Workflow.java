package com.aijobhunter.agent.runtime.domain.workflow;

import java.util.List;

/**
 * Ordered multi-agent workflow definition.
 */
public interface Workflow {

    WorkflowId id();

    String name();

    List<WorkflowStep> steps();
}
