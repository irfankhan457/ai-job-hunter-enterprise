package com.aijobhunter.agent.runtime.infrastructure.workflow;

import com.aijobhunter.agent.runtime.domain.workflow.Workflow;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowId;
import com.aijobhunter.agent.runtime.domain.workflow.WorkflowStep;
import java.util.List;
import java.util.Objects;

public final class SimpleWorkflow implements Workflow {

    private final WorkflowId id;
    private final String name;
    private final List<WorkflowStep> steps;

    public SimpleWorkflow(WorkflowId id, String name, List<WorkflowStep> steps) {
        this.id = Objects.requireNonNull(id);
        this.name = name == null ? id.value() : name;
        this.steps = List.copyOf(Objects.requireNonNull(steps));
    }

    @Override
    public WorkflowId id() {
        return id;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public List<WorkflowStep> steps() {
        return steps;
    }
}
