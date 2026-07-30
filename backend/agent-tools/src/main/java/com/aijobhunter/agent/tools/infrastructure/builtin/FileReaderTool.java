package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolPermission;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolExecutionException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

public final class FileReaderTool extends AbstractBuiltinTool {

    public FileReaderTool() {
        super(ToolMetadata.builder(ToolId.of("file-reader"))
                .name("FileReaderTool")
                .description("Read UTF-8 text files from a configured base path")
                .version(ToolVersion.of(1, 0, 0))
                .category(ToolCategory.IO)
                .capabilities(Set.of("file.read"))
                .permission(ToolPermission.require("tool:file-read"))
                .configurationSchema(Map.of("requiredArgs", Set.of("path")))
                .build());
    }

    @Override
    public ToolResult execute(MapLike input, ToolContext context) throws Exception {
        Path base = resolveBase(context);
        Path target = base.resolve(input.requireString("path")).normalize();
        if (!target.startsWith(base)) {
            throw new ToolExecutionException("Path escapes base directory");
        }
        if (!Files.isRegularFile(target)) {
            throw new ToolExecutionException("Not a file: " + target);
        }
        String content = Files.readString(target, StandardCharsets.UTF_8);
        return ToolResult.ok(Map.of("path", target.toString(), "content", content));
    }

    private static Path resolveBase(ToolContext context) {
        Object base = context.configuration().get("baseDir");
        if (base == null) {
            return Path.of(System.getProperty("java.io.tmpdir")).toAbsolutePath().normalize();
        }
        return Path.of(String.valueOf(base)).toAbsolutePath().normalize();
    }
}
