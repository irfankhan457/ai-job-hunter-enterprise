# Agent Runtime Engine

Provider-agnostic, business-domain-free infrastructure for executing extensible agents inside AI Job Hunter Enterprise.

**Module:** `backend/agent-runtime`  
**Package root:** `com.aijobhunter.agent.runtime`  
**No AI provider SDKs. No resume/job/application logic. No HTTP/OpenAPI** (runtime is library + Spring beans only).

---

## Phases delivered

| Phase | Scope |
|-------|--------|
| **1** | Agent, Registry, Factory, Context, Memory, Execution Engine, Lifecycle, Status, Result |
| **2** | Tools + discovery, Workflows, Event bus, Retry, Scheduler, Metrics, Audit, Plugin SPI, tests, docs |

---

## Architecture (Clean / Hexagonal)

```
application/port     ← inbound & outbound ports (interfaces)
domain/*             ← pure model (agent, tool, workflow, event, policy, spi)
infrastructure/*     ← default adapters (thread-safe)
config/*             ← Spring DI wiring (optional import)
```

Dependency rule: **domain ↛ infrastructure ↛ application ports only**.

---

## Core components

| # | Component | Interface | Default impl |
|---|-----------|-----------|--------------|
| 1 | Agent | `domain.agent.Agent` | (plugins supply) |
| 2 | Agent Registry | `AgentRegistry` | `DefaultAgentRegistry` |
| 3 | Agent Factory | `AgentFactory` | `DefaultAgentFactory` |
| 4 | Agent Context | `AgentContext` | builder |
| 5 | Agent Memory | `AgentMemory` | `InMemoryAgentMemory` |
| 6 | Execution Engine | `AgentExecutionEngine` | `DefaultAgentExecutionEngine` |
| 7 | Lifecycle Manager | `AgentLifecycleManager` | `DefaultAgentLifecycleManager` |
| 8 | Agent Status | `AgentStatus` enum | — |
| 9 | Agent Result | `AgentResult` | factory methods |
| 10 | Tool | `domain.tool.Tool` | (plugins supply) |
| 11 | Tool Registry | `ToolRegistry` | `DefaultToolRegistry` |
| 12 | Tool Discovery | `ToolDiscovery` | `ServiceLoaderToolDiscovery` |
| 13 | Workflow | `domain.workflow.Workflow` | `SimpleWorkflow` |
| 14 | Workflow Executor | `WorkflowExecutor` | `DefaultWorkflowExecutor` |
| 15 | Event Bus | `EventBus` | `InMemoryEventBus` |
| 16 | Retry Policy | `RetryPolicy` | `NoRetryPolicy`, `ExponentialBackoffRetryPolicy` |
| 17 | Scheduler | `SchedulerPort` | `ExecutorSchedulerPort` |
| 18 | Metrics | `AgentMetrics` | `InMemoryAgentMetrics` |
| 19 | Audit Logging | `AuditLogger` | `LoggingAuditLogger` |
| 20 | Plugin SPI | `AgentPlugin` + `PluginLoader` | `ServiceLoaderPluginLoader` |

---

## Sequence: single agent execution

```mermaid
sequenceDiagram
  participant C as Caller
  participant E as AgentExecutionEngine
  participant L as LifecycleManager
  participant B as EventBus
  participant A as Agent
  participant M as Metrics
  participant U as AuditLogger

  C->>E: execute(agent, context)
  E->>L: onCreated / onRunning
  E->>B: publish agent.started
  E->>U: audit agent.start
  loop retry policy
    E->>A: execute(context)
    A-->>E: AgentResult / throws
  end
  E->>L: onTerminal(status)
  E->>M: recordExecution
  E->>B: publish agent.succeeded|failed
  E->>U: audit agent.finish
  E-->>C: AgentResult
```

---

## Sequence: workflow

```mermaid
sequenceDiagram
  participant C as Caller
  participant W as WorkflowExecutor
  participant E as AgentExecutionEngine

  C->>W: execute(workflow, attrs)
  loop each WorkflowStep
    W->>E: executeById(step.agentId)
    E-->>W: AgentResult
    alt failure and not continueOnFailure
      W-->>C: WorkflowResult.failed
    end
  end
  W-->>C: WorkflowResult.ok
```

---

## Plugin SPI

Implement `AgentPlugin` and register via:

1. **ServiceLoader:** `META-INF/services/com.aijobhunter.agent.runtime.domain.spi.AgentPlugin`  
2. **Spring:** beans of type `Agent` / `Tool` can be registered programmatically on the registries  
3. Bootstrap (`AgentRuntimeBootstrap`) loads plugins at `@PostConstruct`

---

## Spring usage

```java
@Import(AgentRuntimeAutoConfiguration.class)
// or component-scan com.aijobhunter.agent.runtime
```

The main application already scans `com.aijobhunter`, so beans are available when the `agent-runtime` module is on the classpath (`app` depends on it).

---

## Thread-safety

- Registries: `ConcurrentHashMap`  
- Memory: `ConcurrentHashMap`  
- Event bus: `CopyOnWriteArrayList` + concurrent maps  
- Lifecycle: concurrent map  
- Metrics: concurrent adders  
- Scheduler: dedicated pool  

Agents themselves should be **stateless** or synchronize their own state; the factory may return shared prototypes.

---

## Testing

| Type | Location |
|------|----------|
| Unit | `DefaultAgentExecutionEngineTest`, registry, memory, event bus, retry, workflow |
| Integration | `AgentRuntimeIntegrationTest` (Spring context, no web) |

```bash
cd backend
mvn -pl agent-runtime -am test
```

---

## Extensibility guidelines

1. New agent types implement `Agent` and register via SPI or registry.  
2. New tools implement `Tool` and register via SPI/discovery.  
3. Replace `EventBus` / `AgentMetrics` / `SchedulerPort` with production adapters (Kafka, Micrometer, etc.) without touching domain.  
4. Never put provider SDKs or job/resume logic in this module.
