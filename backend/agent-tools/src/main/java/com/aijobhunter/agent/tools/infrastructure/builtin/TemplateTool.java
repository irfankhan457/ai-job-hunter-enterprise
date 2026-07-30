package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple mustache-like {{key}} substitution. No templating engine dependency.
 */
public final class TemplateTool extends AbstractBuiltinTool {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{\\s*([a-zA-Z0-9_.-]+)\\s*}}");

    public TemplateTool() {
        super(ToolMetadata.builder(ToolId.of("template"))
                .name("TemplateTool")
                .description("Render {{placeholders}} from a variables map")
                .version(ToolVersion.of(1, 0, 0))
                .category(ToolCategory.TEMPLATE)
                .capabilities(Set.of("template.render"))
                .configurationSchema(Map.of("requiredArgs", Set.of("template")))
                .build());
    }

    @Override
    @SuppressWarnings("unchecked")
    public ToolResult execute(MapLike input, ToolContext context) {
        String template = input.requireString("template");
        Object varsObj = input.get("variables");
        Map<String, Object> vars = varsObj instanceof Map<?, ?> m
                ? (Map<String, Object>) m
                : Map.of();
        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            Object val = vars.get(key);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(val == null ? "" : String.valueOf(val)));
        }
        matcher.appendTail(sb);
        return ToolResult.ok(sb.toString());
    }
}
