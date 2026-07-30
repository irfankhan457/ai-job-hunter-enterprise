package com.aijobhunter.agent.tools.infrastructure.validation;

import com.aijobhunter.agent.tools.application.port.ToolValidator;
import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.error.ToolPermissionException;
import com.aijobhunter.agent.tools.domain.error.ToolValidationException;
import java.util.Map;
import java.util.Objects;

public final class DefaultToolValidator implements ToolValidator {

    @Override
    public void validate(Tool tool, Map<String, Object> input, ToolContext context) {
        Objects.requireNonNull(tool, "tool");
        Objects.requireNonNull(context, "context");
        if (!tool.metadata().permission().isAllowed(context.grantedScopes())) {
            throw new ToolPermissionException(
                    "Caller lacks scopes for tool " + tool.id().value());
        }
        Map<String, Object> schema = tool.metadata().configurationSchema();
        if (schema != null && schema.containsKey("requiredArgs")) {
            Object req = schema.get("requiredArgs");
            if (req instanceof Iterable<?> it) {
                Map<String, Object> in = input == null ? Map.of() : input;
                for (Object o : it) {
                    String key = String.valueOf(o);
                    if (!in.containsKey(key) || in.get(key) == null) {
                        throw new ToolValidationException("Missing required argument: " + key);
                    }
                }
            }
        }
    }
}
