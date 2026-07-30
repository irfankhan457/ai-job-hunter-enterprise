package com.aijobhunter.agent.tools.infrastructure.executor;

import com.aijobhunter.agent.tools.application.port.ToolAudit;
import com.aijobhunter.agent.tools.application.port.ToolConfigurationStore;
import com.aijobhunter.agent.tools.application.port.ToolExecutor;
import com.aijobhunter.agent.tools.application.port.ToolFactory;
import com.aijobhunter.agent.tools.application.port.ToolLifecycleManager;
import com.aijobhunter.agent.tools.application.port.ToolMetrics;
import com.aijobhunter.agent.tools.application.port.ToolValidator;
import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolLifecycleState;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.error.ToolException;
import com.aijobhunter.agent.tools.domain.error.ToolExecutionException;
import com.aijobhunter.agent.tools.domain.error.ToolLifecycleException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class DefaultToolExecutor implements ToolExecutor {

    private final ToolFactory toolFactory;
    private final ToolValidator validator;
    private final ToolMetrics metrics;
    private final ToolAudit audit;
    private final ToolLifecycleManager lifecycleManager;
    private final ToolConfigurationStore configurationStore;

    public DefaultToolExecutor(
            ToolFactory toolFactory,
            ToolValidator validator,
            ToolMetrics metrics,
            ToolAudit audit,
            ToolLifecycleManager lifecycleManager,
            ToolConfigurationStore configurationStore) {
        this.toolFactory = Objects.requireNonNull(toolFactory);
        this.validator = Objects.requireNonNull(validator);
        this.metrics = metrics;
        this.audit = audit;
        this.lifecycleManager = lifecycleManager;
        this.configurationStore = configurationStore;
    }

    @Override
    public ToolResult execute(Tool tool, Map<String, Object> input, ToolContext context) {
        Objects.requireNonNull(tool, "tool");
        ToolContext ctx = enrich(tool, context);
        Instant start = Instant.now();
        audit(ctx, "tool.start", Map.of("toolId", tool.id().value()));
        try {
            ensureReady(tool.id());
            validator.validate(tool, input, ctx);
            ToolResult result = tool.execute(Tool.MapLike.of(input), ctx);
            if (result == null) {
                throw new ToolExecutionException("Tool returned null result");
            }
            record(tool.id(), result.success(), start);
            audit(
                    ctx,
                    "tool.finish",
                    Map.of("toolId", tool.id().value(), "success", result.success()));
            return result;
        } catch (ToolException te) {
            record(tool.id(), false, start);
            auditError(ctx, "tool.error", Map.of("toolId", tool.id().value()), te);
            return ToolResult.fail(te.code(), te.getMessage());
        } catch (Exception ex) {
            record(tool.id(), false, start);
            auditError(ctx, "tool.error", Map.of("toolId", tool.id().value()), ex);
            return ToolResult.fail("TOOL_EXECUTION", ex.getMessage());
        }
    }

    @Override
    public ToolResult execute(ToolId toolId, Map<String, Object> input, ToolContext context) {
        Tool tool = toolFactory.create(toolId);
        return execute(tool, input, context);
    }

    private ToolContext enrich(Tool tool, ToolContext context) {
        ToolContext base = context == null ? ToolContext.builder().build() : context;
        Map<String, Object> config = new HashMap<>(base.configuration());
        if (configurationStore != null) {
            config.putAll(configurationStore.getOrEmpty(tool.id()));
        }
        return ToolContext.builder()
                .invocationId(base.invocationId())
                .correlationId(base.correlationId())
                .callerId(base.callerId().orElse(null))
                .grantedScopes(base.grantedScopes())
                .attributes(base.attributes())
                .configuration(config)
                .startedAt(base.startedAt())
                .build();
    }

    private void ensureReady(ToolId toolId) {
        if (lifecycleManager == null) {
            return;
        }
        ToolLifecycleState state = lifecycleManager.stateOf(toolId).orElse(ToolLifecycleState.READY);
        if (state == ToolLifecycleState.STOPPED || state == ToolLifecycleState.FAILED) {
            throw new ToolLifecycleException("Tool not ready: " + toolId + " state=" + state);
        }
    }

    private void record(ToolId id, boolean success, Instant start) {
        if (metrics != null) {
            metrics.recordInvocation(id, success, Duration.between(start, Instant.now()));
        }
    }

    private void audit(ToolContext ctx, String action, Map<String, Object> details) {
        if (audit != null) {
            audit.info(action, ctx.correlationId(), details);
        }
    }

    private void auditError(ToolContext ctx, String action, Map<String, Object> details, Throwable error) {
        if (audit != null) {
            audit.error(action, ctx.correlationId(), details, error);
        }
    }
}
