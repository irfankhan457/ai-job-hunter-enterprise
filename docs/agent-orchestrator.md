# AI Orchestrator

Production multi-agent orchestration **on top of** the existing Agent Runtime Engine.

**Module:** `backend/agent-orchestrator`  
**Depends on:** `agent-runtime` only (runtime is **not** modified)  
**No business logic, no resume/jobs, no AI provider SDKs, no HTTP/OpenAPI.**

---

## Architecture

```
application/port     Orchestrator, planners, engines, resilience ports
domain/model         Plan, Node, Graph, Result, SharedWorkflowMemory
infrastructure/*     Default adapters (thread-safe)
config/*             Spring DI (AgentOrchestratorConfiguration)
```

Hexagonal rule: domain has no Spring; infrastructure implements ports; orchestrator calls **runtime** only via `AgentExecutionEngine` / `EventBus` / `SchedulerPort`.

---

## Components (1–20)

| # | Component | Port / type | Default |
|---|-----------|-------------|---------|
| 1 | Orchestrator | `Orchestrator` | `DefaultOrchestrator` |
| 2 | Default implementation | — | `DefaultOrchestrator` |
| 3 | Execution Planner | `ExecutionPlanner` | `DefaultExecutionPlanner` |
| 4 | Dependency Resolver | `DependencyResolver` | `DefaultDependencyResolver` |
| 5 | Agent Graph Builder (DAG) | `AgentGraphBuilder` | `DefaultAgentGraphBuilder` |
| 6 | Parallel Execution Engine | `ParallelExecutionEngine` | `DefaultParallelExecutionEngine` |
| 7 | Sequential Execution Engine | `SequentialExecutionEngine` | `DefaultSequentialExecutionEngine` |
| 8 | Conditional Execution Engine | `ConditionalExecutionEngine` | `DefaultConditionalExecutionEngine` |
| 9 | Agent Result Aggregator | `AgentResultAggregator` | `DefaultAgentResultAggregator` |
| 10 | Context Propagation | `ContextPropagator` | `DefaultContextPropagator` |
| 11 | Shared Workflow Memory | `SharedWorkflowMemory` | `ConcurrentSharedWorkflowMemory` |
| 12 | Timeout Manager | `TimeoutManager` | `DefaultTimeoutManager` |
| 13 | Circuit Breaker | `CircuitBreaker` | `DefaultCircuitBreaker` |
| 14 | Retry Coordination | `RetryCoordinator` | `DefaultRetryCoordinator` |
| 15 | Compensation Handler | `CompensationHandler` | `DefaultCompensationHandler` |
| 16 | Failure Recovery | `FailureRecovery` | `DefaultFailureRecovery` |
| 17 | Execution History | `ExecutionHistory` | `InMemoryExecutionHistory` |
| 18 | Orchestrator Metrics | `OrchestratorMetrics` | `InMemoryOrchestratorMetrics` |
| 19 | Audit Trail | `OrchestratorAuditTrail` | `LoggingOrchestratorAuditTrail` |
| 20 | Event Publisher | `OrchestratorEventPublisher` | `RuntimeEventPublisherAdapter` |

---

## Execution modes

| Mode | Behavior |
|------|----------|
| `SEQUENTIAL` | Nodes in plan order, one after another |
| `PARALLEL` | All nodes concurrent |
| `DAG` | Topological levels; nodes in a level run in parallel |
| `CONDITIONAL` | Sequential with optional `condition(key, equals)` on shared memory |

---

## Sequence: DAG orchestration

```mermaid
sequenceDiagram
  participant C as Caller
  participant O as DefaultOrchestrator
  participant P as ExecutionPlanner
  participant Par as ParallelExecutionEngine
  participant N as NodeRunner
  participant R as AgentExecutionEngine
  participant H as ExecutionHistory

  C->>O: orchestrate(request)
  O->>P: plan(DAG)
  P-->>O: AgentGraph levels
  loop each level
    O->>Par: execute(level nodes)
    loop each node (parallel)
      Par->>N: run(node)
      N->>R: executeById(agentId, attrs)
      R-->>N: AgentResult
      N-->>Par: NodeExecutionRecord
    end
  end
  O->>H: record(OrchestrationResult)
  O-->>C: OrchestrationResult
```

---

## Sequence: failure + compensation

```mermaid
sequenceDiagram
  participant O as Orchestrator
  participant F as FailureRecovery
  participant C as CompensationHandler
  participant N as NodeRunner

  O->>O: node hard-fails
  O->>F: recover(failedNode, completed)
  F->>C: compensate(succeeded in reverse)
  loop compensation agents
    C->>N: run(compensationNode)
  end
  F-->>O: COMPENSATED + records
```

---

## Spring usage

```java
@Import({AgentRuntimeAutoConfiguration.class, AgentOrchestratorConfiguration.class})
// component-scan com.aijobhunter also picks both up when modules are on the classpath
```

`app` depends on `agent-orchestrator`.

---

## Tests

```bash
cd backend
mvn -pl agent-orchestrator -am test
```

- Unit: DAG builder, sequential/parallel/conditional orchestration  
- Integration: Spring wiring with runtime + orchestrator  

---

## Extensibility

- Swap `CircuitBreaker`, `TimeoutManager`, `ExecutionHistory`, metrics with production adapters.  
- New plan modes can be added without changing agent-runtime.  
- Never put provider or job/resume logic in this module.
