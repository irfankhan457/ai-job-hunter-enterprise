package com.aijobhunter.agent.tools.support;

import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolPermission;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/** Configurable test tool. */
public final class FixedTool implements Tool {

    private final ToolMetadata metadata;
    private final BiFunction<MapLike, ToolContext, ToolResult> handler;

    public FixedTool(String id, BiFunction<MapLike, ToolContext, ToolResult> handler) {
        this(
                ToolMetadata.builder(ToolId.of(id))
                        .name(id)
                        .description("test tool")
                        .version(ToolVersion.of(1, 0, 0))
                        .category(ToolCategory.CUSTOM)
                        .capabilities(Set.of("test"))
                        .permission(ToolPermission.open())
                        .build(),
                handler);
    }

    public FixedTool(ToolMetadata metadata, BiFunction<MapLike, ToolContext, ToolResult> handler) {
        this.metadata = metadata;
        this.handler = handler;
    }

    public static FixedTool echo(String id) {
        return new FixedTool(id, (input, ctx) -> ToolResult.ok(Map.of("echo", input.get("value"))));
    }

    public static FixedTool failing(String id, RuntimeException ex) {
        return new FixedTool(id, (input, ctx) -> {
            throw ex;
        });
    }

    @Override
    public ToolMetadata metadata() {
        return metadata;
    }

    @Override
    public ToolResult execute(MapLike input, ToolContext context) {
        return handler.apply(input, context);
    }
}
