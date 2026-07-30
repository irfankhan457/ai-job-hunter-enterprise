package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolExecutionException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class TextTool extends AbstractBuiltinTool {

    public TextTool() {
        super(ToolMetadata.builder(ToolId.of("text"))
                .name("TextTool")
                .description("Basic text transforms: upper, lower, trim, wordCount")
                .version(ToolVersion.of(1, 0, 0))
                .category(ToolCategory.TEXT)
                .capabilities(Set.of("text.transform", "text.stats"))
                .configurationSchema(Map.of("requiredArgs", Set.of("op", "text")))
                .build());
    }

    @Override
    public ToolResult execute(MapLike input, ToolContext context) {
        String op = input.requireString("op").toLowerCase(Locale.ROOT);
        String text = input.requireString("text");
        return switch (op) {
            case "upper" -> ToolResult.ok(text.toUpperCase(Locale.ROOT));
            case "lower" -> ToolResult.ok(text.toLowerCase(Locale.ROOT));
            case "trim" -> ToolResult.ok(text.trim());
            case "wordcount" -> {
                String t = text.trim();
                int count = t.isEmpty() ? 0 : t.split("\\s+").length;
                yield ToolResult.ok(Map.of("words", count, "chars", text.length()));
            }
            case "uniquewords" -> ToolResult.ok(Arrays.stream(text.toLowerCase(Locale.ROOT).split("\\W+"))
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.toCollection(java.util.LinkedHashSet::new)));
            default -> throw new ToolExecutionException("Unknown op: " + op);
        };
    }
}
