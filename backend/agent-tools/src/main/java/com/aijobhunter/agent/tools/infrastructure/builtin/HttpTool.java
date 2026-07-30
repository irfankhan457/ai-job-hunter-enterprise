package com.aijobhunter.agent.tools.infrastructure.builtin;

import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolContext;
import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import com.aijobhunter.agent.tools.domain.ToolPermission;
import com.aijobhunter.agent.tools.domain.ToolResult;
import com.aijobhunter.agent.tools.domain.ToolVersion;
import com.aijobhunter.agent.tools.domain.error.ToolExecutionException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Minimal HTTP client tool (GET/POST). No AI provider specifics.
 */
public final class HttpTool extends AbstractBuiltinTool {

    private final HttpClient client;

    public HttpTool() {
        this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
    }

    public HttpTool(HttpClient client) {
        super(ToolMetadata.builder(ToolId.of("http"))
                .name("HttpTool")
                .description("Perform HTTP GET/POST requests")
                .version(ToolVersion.of(1, 0, 0))
                .category(ToolCategory.NETWORK)
                .capabilities(Set.of("http.get", "http.post"))
                .permission(ToolPermission.require("tool:http"))
                .configurationSchema(Map.of("requiredArgs", Set.of("url", "method")))
                .build());
        this.client = client;
    }

    @Override
    public ToolResult execute(MapLike input, ToolContext context) throws Exception {
        String method = input.requireString("method").toUpperCase();
        String url = input.requireString("url");
        int timeoutSec = Integer.parseInt(input.optionalString("timeoutSeconds", "15"));
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSec));
        if ("GET".equals(method)) {
            builder.GET();
        } else if ("POST".equals(method)) {
            String body = input.optionalString("body", "");
            builder.header("Content-Type", input.optionalString("contentType", "application/json"));
            builder.POST(HttpRequest.BodyPublishers.ofString(body));
        } else {
            throw new ToolExecutionException("Unsupported method: " + method);
        }
        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("status", response.statusCode());
        out.put("body", response.body());
        return ToolResult.ok(out);
    }
}
