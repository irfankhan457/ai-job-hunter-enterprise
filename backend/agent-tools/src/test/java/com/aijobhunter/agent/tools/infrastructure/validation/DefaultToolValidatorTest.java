package com.aijobhunter.agent.tools.infrastructure.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolPermission;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolPermissionException;
import com.aijobhunter.agent.tools.domain.error.ToolValidationException;
import com.aijobhunter.agent.tools.support.FixedTool;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DefaultToolValidatorTest {

    private final DefaultToolValidator validator = new DefaultToolValidator();

    @Test
    void allowsOpenTool() {
        FixedTool tool = FixedTool.echo("echo");
        assertDoesNotThrow(() ->
                validator.validate(tool, Map.of("value", "x"), ToolContext.builder().build()));
    }

    @Test
    void rejectsMissingScope() {
        FixedTool tool = new FixedTool(
                ToolMetadata.builder(ToolId.of("secured"))
                        .version(ToolVersion.of(1, 0, 0))
                        .category(ToolCategory.NETWORK)
                        .permission(ToolPermission.require("tool:http"))
                        .build(),
                (in, ctx) -> null);

        assertThrows(
                ToolPermissionException.class,
                () -> validator.validate(tool, Map.of(), ToolContext.builder().build()));
    }

    @Test
    void rejectsMissingRequiredArgs() {
        FixedTool tool = new FixedTool(
                ToolMetadata.builder(ToolId.of("req"))
                        .version(ToolVersion.of(1, 0, 0))
                        .configurationSchema(Map.of("requiredArgs", Set.of("op")))
                        .permission(ToolPermission.open())
                        .build(),
                (in, ctx) -> null);

        assertThrows(
                ToolValidationException.class,
                () -> validator.validate(tool, Map.of(), ToolContext.builder().build()));

        assertDoesNotThrow(() -> validator.validate(
                tool,
                Map.of("op", "x"),
                ToolContext.builder().grantedScopes(Set.of()).build()));
    }

    @Test
    void allowsWithGrantedScopes() {
        FixedTool tool = new FixedTool(
                ToolMetadata.builder(ToolId.of("secured"))
                        .version(ToolVersion.of(1, 0, 0))
                        .permission(ToolPermission.require("tool:http"))
                        .build(),
                (in, ctx) -> null);

        assertDoesNotThrow(() -> validator.validate(
                tool, Map.of(), ToolContext.builder().grantedScopes(Set.of("tool:http")).build()));
    }
}
