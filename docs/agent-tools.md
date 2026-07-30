# Agent Tools Framework

Production-grade, plugin-friendly tool framework for agents in AI Job Hunter Enterprise.

**Module:** `backend/agent-tools`  
**Package root:** `com.aijobhunter.agent.tools`  
**No AI provider SDKs. No resume/job/application logic. No HTTP/OpenAPI** (library + Spring beans only).

Independent of `agent-runtime` and `agent-orchestrator` so MCP connectors and external tools can plug in without changing the runtime.

---

## Goals

| Goal | How |
|------|-----|
| Reusable tools for any agent | `Tool` interface + `ToolExecutor` |
| Plugin friendly | `ToolPlugin` ServiceLoader SPI |
| Thread-safe | Concurrent maps / immutable domain models |
| Clean / Hexagonal | domain · ports · infrastructure · config |
| Future MCP | Implement `Tool` or `ToolPlugin`; no runtime edits |
| Production concerns | permissions, validation, lifecycle, metrics, audit, health, versioning |

---

## Architecture (Clean / Hexagonal)

```
application/port     ← ToolRegistry, ToolFactory, ToolExecutor, ToolValidator,
                       ToolDiscovery, ToolLifecycleManager, ToolMetrics, ToolAudit,
                       ToolConfigurationStore, ToolHealthCheck, ToolCapabilityDiscovery,
                       ToolAutoRegistration, ToolPluginLoader
domain/*             ← Tool, ToolMetadata, ToolContext, ToolResult, ToolPermission,
                       ToolVersion, ToolCategory, lifecycle, errors, spi.ToolPlugin
infrastructure/*     ← default adapters + built-in tools
config/*             ← AgentToolsConfiguration (Spring DI + auto-registration)
```

**Dependency rule:** domain has no Spring/infra imports; infrastructure implements ports; config wires beans.

```
┌──────────────────────────────────────────────────────────┐
│  Callers (agents, orchestrator adapters, future MCP)     │
└───────────────────────────┬──────────────────────────────┘
                            │ ToolExecutor / ToolCapabilityDiscovery
┌───────────────────────────▼──────────────────────────────┐
│  Application ports                                        │
└───────────────────────────┬──────────────────────────────┘
          ┌─────────────────┼─────────────────┐
          ▼                 ▼                 ▼
   DefaultToolExecutor  DefaultToolRegistry  ServiceLoader*
          │                 │
          ▼                 ▼
      domain.Tool      BuiltinTools / plugins
```

---

## Framework components (20)

| # | Component | Type | Default |
|---|-----------|------|---------|
| 1 | Tool interface | `domain.Tool` | built-ins + plugins |
| 2 | ToolRegistry | port | `DefaultToolRegistry` |
| 3 | ToolFactory | port | `DefaultToolFactory` |
| 4 | ToolExecutor | port | `DefaultToolExecutor` |
| 5 | ToolMetadata | domain | builder |
| 6 | ToolContext | domain | builder (immutable) |
| 7 | ToolResult | domain | `ok` / `fail` |
| 8 | ToolPermission | domain | `open()` / `require(scopes…)` |
| 9 | ToolValidator | port | `DefaultToolValidator` |
| 10 | ToolException hierarchy | domain.error | `ToolException` + subtypes |
| 11 | Tool Metrics | port | `InMemoryToolMetrics` |
| 12 | Tool Audit | port | `LoggingToolAudit` |
| 13 | Tool Discovery | port | `ServiceLoaderToolDiscovery` |
| 14 | Tool Lifecycle | port | `DefaultToolLifecycleManager` |
| 15 | Tool Versioning | domain | `ToolVersion` + registry keys `id@version` |
| 16 | Tool Categories | domain | `ToolCategory` enum |
| 17 | Tool Capability Discovery | port | `DefaultToolCapabilityDiscovery` |
| 18 | Tool Configuration | port | `InMemoryToolConfigurationStore` |
| 19 | Tool Health Checks | port | `DefaultToolHealthCheck` |
| 20 | Tool Auto Registration | port | `DefaultToolAutoRegistration` |

---

## Built-in tools

| Tool ID | Class | Category | Capabilities | Scopes |
|---------|-------|----------|--------------|--------|
| `json` | `JsonTool` | DATA | json.parse, json.stringify | open |
| `http` | `HttpTool` | NETWORK | http.get, http.post | `tool:http` |
| `file-reader` | `FileReaderTool` | IO | file.read | `tool:file-read` |
| `file-writer` | `FileWriterTool` | IO | file.write | `tool:file-write` |
| `markdown` | `MarkdownTool` | DOCUMENT | markdown.headings, markdown.strip | open |
| `csv` | `CsvTool` | DATA | csv.parse | open |
| `text` | `TextTool` | TEXT | text.transform, text.stats | open |
| `template` | `TemplateTool` | TEMPLATE | template.render | open |

File tools resolve paths under `configuration.baseDir` (default: JVM temp dir) and reject path escape.

---

## Sequence: tool invocation

```mermaid
sequenceDiagram
  participant C as Caller
  participant E as ToolExecutor
  participant F as ToolFactory
  participant R as ToolRegistry
  participant L as LifecycleManager
  participant V as ToolValidator
  participant T as Tool
  participant M as Metrics
  participant A as Audit
  participant S as ConfigStore

  C->>E: execute(toolId, input, context)
  E->>F: create(toolId)
  F->>R: find(toolId)
  R-->>F: Tool
  F-->>E: Tool
  E->>S: getOrEmpty(toolId)
  E->>E: enrich context with config
  E->>A: audit tool.start
  E->>L: stateOf(toolId)
  alt STOPPED or FAILED
    E->>M: record failure
    E->>A: audit tool.error
    E-->>C: ToolResult.fail(TOOL_LIFECYCLE)
  end
  E->>V: validate(tool, input, context)
  alt permission or args invalid
    E->>M: record failure
    E->>A: audit tool.error
    E-->>C: ToolResult.fail(TOOL_PERMISSION|TOOL_VALIDATION)
  end
  E->>T: execute(MapLike, context)
  T-->>E: ToolResult
  E->>M: recordInvocation
  E->>A: audit tool.finish
  E-->>C: ToolResult
```

---

## Sequence: auto-registration bootstrap

```mermaid
sequenceDiagram
  participant Spring as Spring Context
  participant B as ToolFrameworkBootstrap
  participant AR as ToolAutoRegistration
  participant BI as BuiltinTools
  participant PL as ToolPluginLoader
  participant D as ToolDiscovery
  participant R as ToolRegistry
  participant L as LifecycleManager

  Spring->>B: @PostConstruct start()
  B->>AR: registerAll()
  AR->>BI: all()
  loop each built-in
    AR->>R: register(tool)
    AR->>L: onRegistered / onReady
  end
  AR->>PL: loadPlugins()
  loop each plugin tool
    AR->>R: register(tool)
    AR->>L: onRegistered / onReady
  end
  AR->>D: discover()
  loop each discovered tool
    AR->>R: register(tool)
    AR->>L: onRegistered / onReady
  end
  AR-->>B: count
```

---

## Sequence: capability discovery

```mermaid
sequenceDiagram
  participant C as Caller
  participant CD as ToolCapabilityDiscovery
  participant R as ToolRegistry

  C->>CD: allCapabilities() / findByCapability / catalog
  CD->>R: listMetadata() / findByCapability / findByCategory
  R-->>CD: tools metadata
  CD-->>C: capability catalog
```

---

## Plugin SPI (MCP-ready)

Implement `com.aijobhunter.agent.tools.domain.spi.ToolPlugin`:

```java
public interface ToolPlugin {
    String pluginId();
    List<Tool> tools();
}
```

Register via ServiceLoader:

```
META-INF/services/com.aijobhunter.agent.tools.domain.spi.ToolPlugin
```

Or programmatically:

```java
toolRegistry.register(myTool);
lifecycleManager.onRegistered(myTool.id());
lifecycleManager.onReady(myTool.id());
```

**MCP path (future):** an MCP connector module implements `Tool` (or a bridge that adapts MCP tool schemas to `ToolMetadata` + `execute`) and packages a `ToolPlugin`. No changes required in `agent-runtime`, `agent-orchestrator`, or this module’s core contracts.

---

## Exception hierarchy

```
ToolException (code)
├── ToolNotFoundException     TOOL_NOT_FOUND
├── ToolValidationException   TOOL_VALIDATION
├── ToolPermissionException   TOOL_PERMISSION
├── ToolExecutionException    TOOL_EXECUTION
└── ToolLifecycleException    TOOL_LIFECYCLE
```

`DefaultToolExecutor` converts exceptions to `ToolResult.fail(code, message)` so callers always get a structured result.

---

## Lifecycle states

`INITIALIZING` → `REGISTERED` → `READY` → (`DEGRADED` | `FAILED` | `STOPPED`)

Executor allows READY/REGISTERED/DEGRADED; blocks STOPPED and FAILED.

---

## Spring usage

```java
@Import(AgentToolsConfiguration.class)
// beans: ToolRegistry, ToolFactory, ToolExecutor, ToolValidator,
// ToolLifecycleManager, ToolMetrics, ToolAudit, ToolDiscovery,
// ToolPluginLoader, ToolCapabilityDiscovery, ToolHealthCheck,
// ToolConfigurationStore, ToolAutoRegistration
```

Import is automatic when the app depends on `agent-tools` and imports configuration (or scans the package). Bootstrap registers the 8 built-ins at startup.

### Example invocation

```java
ToolResult r = toolExecutor.execute(
    ToolId.of("template"),
    Map.of("template", "Hi {{name}}", "variables", Map.of("name", "Ada")),
    ToolContext.builder()
        .callerId("agent-1")
        .grantedScopes(Set.of())
        .correlationId(UUID.randomUUID().toString())
        .build());
```

### Secured tool example

```java
ToolContext ctx = ToolContext.builder()
    .grantedScopes(Set.of("tool:http"))
    .build();
toolExecutor.execute(ToolId.of("http"),
    Map.of("url", "https://example.com", "method", "GET"), ctx);
```

---

## Thread safety

| Component | Approach |
|-----------|----------|
| Registry | `ConcurrentHashMap` |
| Lifecycle | `ConcurrentHashMap` |
| Metrics | `ConcurrentHashMap` + `LongAdder` |
| Config store | `ConcurrentHashMap` |
| Domain models | immutable |
| Tools | built-ins are stateless (shared `ObjectMapper`/`HttpClient` are concurrent-safe for read paths used here) |

---

## Tests

| Suite | Location |
|-------|----------|
| Unit | `src/test/java/.../domain`, `infrastructure/**` |
| Built-ins | `infrastructure/builtin/BuiltinToolsTest` |
| Integration | `AgentToolsIntegrationTest` (Spring Boot, auto-registration, permissions, validation) |

Run:

```bash
mvn -pl agent-tools -am test
```

---

## Non-goals (this module)

- Resume parsing, job search, applications, billing
- AI provider SDKs or prompt orchestration
- HTTP controllers / OpenAPI for tools
- Coupling to `agent-runtime`’s simpler `Tool` type (bridge can be added later without changing either core)

---

## Versioning note

Registry stores:

- Latest-by-id: `find(ToolId)`
- Exact version: `find(ToolId, ToolVersion)` keyed as `id@major.minor.patch`

Replacing a tool with a new version updates the latest pointer and adds a version key.
