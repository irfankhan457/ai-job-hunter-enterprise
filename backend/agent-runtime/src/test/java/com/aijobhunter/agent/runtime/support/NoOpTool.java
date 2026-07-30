package com.aijobhunter.agent.runtime.support;

import com.aijobhunter.agent.runtime.domain.tool.Tool;
import com.aijobhunter.agent.runtime.domain.tool.ToolId;
import com.aijobhunter.agent.runtime.domain.tool.ToolRequest;
import com.aijobhunter.agent.runtime.domain.tool.ToolResult;

public final class NoOpTool implements Tool {

    private final ToolId id;

    public NoOpTool(String id) {
        this.id = ToolId.of(id);
    }

    @Override
    public ToolId id() {
        return id;
    }

    @Override
    public String name() {
        return id.value();
    }

    @Override
    public ToolResult invoke(ToolRequest request) {
        return ToolResult.ok(request.arguments());
    }
}
