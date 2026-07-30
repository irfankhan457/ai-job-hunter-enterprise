package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolExecutionException;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CsvTool extends AbstractBuiltinTool {

    private final CsvMapper csvMapper;

    public CsvTool() {
        this(new CsvMapper());
    }

    public CsvTool(CsvMapper csvMapper) {
        super(ToolMetadata.builder(ToolId.of("csv"))
                .name("CsvTool")
                .description("Parse CSV text into row maps")
                .version(ToolVersion.of(1, 0, 0))
                .category(ToolCategory.DATA)
                .capabilities(Set.of("csv.parse"))
                .configurationSchema(Map.of("requiredArgs", Set.of("text")))
                .build());
        this.csvMapper = csvMapper == null ? new CsvMapper() : csvMapper;
    }

    @Override
    public ToolResult execute(MapLike input, ToolContext context) throws Exception {
        String op = input.optionalString("op", "parse").toLowerCase();
        if (!"parse".equals(op)) {
            throw new ToolExecutionException("Unknown op: " + op);
        }
        String text = input.requireString("text");
        CsvSchema schema = CsvSchema.emptySchema().withHeader();
        try (MappingIterator<Map<String, String>> it =
                csvMapper.readerFor(Map.class).with(schema).readValues(text)) {
            List<Map<String, String>> rows = new ArrayList<>();
            while (it.hasNext()) {
                rows.add(it.next());
            }
            return ToolResult.ok(rows);
        }
    }
}
