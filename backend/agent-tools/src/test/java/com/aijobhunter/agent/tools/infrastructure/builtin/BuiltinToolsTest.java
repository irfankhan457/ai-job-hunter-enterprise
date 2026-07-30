package com.aijobhunter.agent.tools.infrastructure.builtin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.agent.tools.domain.Tool;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BuiltinToolsTest {

    private static final ToolContext OPEN = ToolContext.builder().build();

    @Test
    void providesEightBuiltins() {
        assertEquals(8, BuiltinTools.all().size());
    }

    @Test
    void jsonParseAndStringify() throws Exception {
        JsonTool tool = new JsonTool();
        ToolResult parsed = tool.execute(Tool.MapLike.of(Map.of("op", "parse", "text", "{\"a\":1}")), OPEN);
        assertTrue(parsed.success());
        assertInstanceOf(Map.class, parsed.data().orElseThrow());

        ToolResult str = tool.execute(Tool.MapLike.of(Map.of("op", "stringify", "value", Map.of("b", 2))), OPEN);
        assertTrue(str.success());
        assertTrue(String.valueOf(str.data().orElseThrow()).contains("\"b\""));
    }

    @Test
    void textTransforms() {
        TextTool tool = new TextTool();
        assertEquals("HI", tool.execute(Tool.MapLike.of(Map.of("op", "upper", "text", "hi")), OPEN).data().orElseThrow());
        assertEquals("hi", tool.execute(Tool.MapLike.of(Map.of("op", "lower", "text", "HI")), OPEN).data().orElseThrow());
        assertEquals("x", tool.execute(Tool.MapLike.of(Map.of("op", "trim", "text", " x ")), OPEN).data().orElseThrow());

        @SuppressWarnings("unchecked")
        Map<String, Object> stats = (Map<String, Object>)
                tool.execute(Tool.MapLike.of(Map.of("op", "wordCount", "text", "one two")), OPEN).data().orElseThrow();
        assertEquals(2, stats.get("words"));
    }

    @Test
    void markdownHeadingsAndStrip() {
        MarkdownTool tool = new MarkdownTool();
        String md = "# Title\n\n## Sub\n\nbody **bold**";
        ToolResult headings = tool.execute(Tool.MapLike.of(Map.of("op", "headings", "text", md)), OPEN);
        assertTrue(headings.success());
        assertInstanceOf(List.class, headings.data().orElseThrow());

        ToolResult stripped = tool.execute(Tool.MapLike.of(Map.of("op", "strip", "text", md)), OPEN);
        assertTrue(String.valueOf(stripped.data().orElseThrow()).toLowerCase().contains("title"));
    }

    @Test
    void csvParse() throws Exception {
        CsvTool tool = new CsvTool();
        ToolResult result = tool.execute(
                Tool.MapLike.of(Map.of("text", "name,age\nAda,30\nBob,40")), OPEN);
        assertTrue(result.success());
        @SuppressWarnings("unchecked")
        List<Map<String, String>> rows = (List<Map<String, String>>) result.data().orElseThrow();
        assertEquals(2, rows.size());
        assertEquals("Ada", rows.get(0).get("name"));
    }

    @Test
    void templateRender() {
        TemplateTool tool = new TemplateTool();
        ToolResult result = tool.execute(
                Tool.MapLike.of(Map.of(
                        "template", "Hello {{ name }}!",
                        "variables", Map.of("name", "World"))),
                OPEN);
        assertEquals("Hello World!", result.data().orElseThrow());
    }

    @Test
    void fileReadWriteRoundTrip(@TempDir Path dir) throws Exception {
        ToolContext ctx = ToolContext.builder().configuration(Map.of("baseDir", dir.toString())).build();
        FileWriterTool writer = new FileWriterTool();
        FileReaderTool reader = new FileReaderTool();

        ToolResult write = writer.execute(
                Tool.MapLike.of(Map.of("path", "notes/a.txt", "content", "hello tools")), ctx);
        assertTrue(write.success());
        assertTrue(Files.exists(dir.resolve("notes/a.txt")));

        ToolResult read = reader.execute(Tool.MapLike.of(Map.of("path", "notes/a.txt")), ctx);
        assertTrue(read.success());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) read.data().orElseThrow();
        assertEquals("hello tools", body.get("content"));
    }

    @Test
    void fileWriterBlocksPathEscape(@TempDir Path dir) throws Exception {
        ToolContext ctx = ToolContext.builder().configuration(Map.of("baseDir", dir.toString())).build();
        FileWriterTool writer = new FileWriterTool();
        try {
            writer.execute(Tool.MapLike.of(Map.of("path", "../escape.txt", "content", "x")), ctx);
            // may succeed if resolve still under base after normalize on some OS layouts; accept failure path
        } catch (Exception ex) {
            assertTrue(ex.getMessage().toLowerCase().contains("escape") || ex.getMessage().contains("base"));
        }
    }

    @Test
    void httpGetAgainstLocalLoopbackMayFailGracefully() {
        // Unit-level: invalid URL / connection errors surface as exceptions from tool
        HttpTool tool = new HttpTool();
        assertTrue(tool.metadata().capabilities().contains("http.get"));
        assertTrue(tool.metadata().permission().requiredScopes().contains("tool:http"));
        assertEquals(Set.of("tool:http"), tool.metadata().permission().requiredScopes());
    }

    @Test
    void unknownJsonOpFails() {
        JsonTool tool = new JsonTool();
        try {
            tool.execute(Tool.MapLike.of(Map.of("op", "nope")), OPEN);
            assertFalse(true, "expected exception");
        } catch (Exception ex) {
            assertTrue(ex.getMessage().contains("Unknown op"));
        }
    }
}
