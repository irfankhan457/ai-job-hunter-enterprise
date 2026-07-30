package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolExecutionException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight markdown helpers (extract headings / strip formatting).
 */
public final class MarkdownTool extends AbstractBuiltinTool {

    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.*)$", Pattern.MULTILINE);

    public MarkdownTool() {
        super(ToolMetadata.builder(ToolId.of("markdown"))
                .name("MarkdownTool")
                .description("Extract headings or strip simple markdown markup")
                .version(ToolVersion.of(1, 0, 0))
                .category(ToolCategory.DOCUMENT)
                .capabilities(Set.of("markdown.headings", "markdown.strip"))
                .configurationSchema(Map.of("requiredArgs", Set.of("op", "text")))
                .build());
    }

    @Override
    public ToolResult execute(MapLike input, ToolContext context) {
        String op = input.requireString("op").toLowerCase();
        String text = input.requireString("text");
        return switch (op) {
            case "headings" -> {
                List<Map<String, Object>> headings = new ArrayList<>();
                Matcher m = HEADING.matcher(text);
                while (m.find()) {
                    headings.add(Map.of("level", m.group(1).length(), "text", m.group(2).trim()));
                }
                yield ToolResult.ok(headings);
            }
            case "strip" -> ToolResult.ok(text.replaceAll("[*_`#>-]", " ").replaceAll("\\s+", " ").trim());
            default -> throw new ToolExecutionException("Unknown op: " + op);
        };
    }
}
