package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import java.util.Objects;

public abstract class AbstractBuiltinTool implements Tool {

    private final ToolMetadata metadata;

    protected AbstractBuiltinTool(ToolMetadata metadata) {
        this.metadata = Objects.requireNonNull(metadata);
    }

    @Override
    public ToolMetadata metadata() {
        return metadata;
    }
}
