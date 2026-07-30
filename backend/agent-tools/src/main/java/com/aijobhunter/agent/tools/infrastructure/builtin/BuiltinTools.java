package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.Tool;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;

/**
 * Factory for built-in generic tools (no business domain).
 */
public final class BuiltinTools {

    private BuiltinTools() {
    }

    public static List<Tool> all() {
        ObjectMapper mapper = new ObjectMapper();
        return List.of(
                new JsonTool(mapper),
                new HttpTool(),
                new FileReaderTool(),
                new FileWriterTool(),
                new MarkdownTool(),
                new CsvTool(),
                new TextTool(),
                new TemplateTool());
    }
}
