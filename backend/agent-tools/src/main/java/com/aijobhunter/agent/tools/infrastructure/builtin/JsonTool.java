package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolExecutionException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Parse or stringify JSON. Ops: parse | stringify
 */
public final class JsonTool extends AbstractBuiltinTool {

    private final ObjectMapper mapper;

    public JsonTool(ObjectMapper mapper) {
        super(ToolMetadata.builder(ToolId.of("json"))
                .name("JsonTool")
                .description("Parse or stringify JSON payloads")
                .version(ToolVersion.of(1, 0, 0))
                .category(ToolCategory.DATA)
                .capabilities(Set.of("json.parse", "json.stringify"))
                .configurationSchema(Map.of("requiredArgs", Set.of("op")))
                .build());
        this.mapper = mapper == null ? new ObjectMapper() : mapper;
    }

    public JsonTool() {
        this(new ObjectMapper());
    }

    @Override
    public ToolResult execute(MapLike input, ToolContext context) throws Exception {
        String op = input.requireString("op").toLowerCase();
        return switch (op) {
            case "parse" -> {
                String text = input.requireString("text");
                JsonNode node = mapper.readTree(text);
                yield ToolResult.ok(mapper.convertValue(node, Object.class));
            }
            case "stringify" -> {
                Object value = input.get("value");
                yield ToolResult.ok(mapper.writeValueAsString(value));
            }
            case "pretty" -> {
                String text = input.requireString("text");
                Object tree = mapper.readTree(text);
                yield ToolResult.ok(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(tree));
            }
            default -> throw new ToolExecutionException("Unknown op: " + op);
        };
    }
}
