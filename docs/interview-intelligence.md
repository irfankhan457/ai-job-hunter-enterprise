# Interview Intelligence

Bounded context for interview preparation workspaces (profile + job scoped).

## Architecture

```
REST Controllers
  ├── InterviewIntelligenceController   (prep, questions, enrich, model-answers, practice)
  ├── MockInterviewController           (mock sessions)
  └── LearningIntelligenceController    (gaps, plan, readiness, progress)
           │
Application services
  ├── InterviewIntelligenceApplicationService
  ├── MockInterviewApplicationService
  ├── LearningIntelligenceApplicationService
  └── InterviewIntelligenceMaintenanceService  (jobs)
           │
Ports: InterviewAIPort · InterviewPrepRepositoryPort · MockInterviewRepositoryPort
       ProfileQueryPort · JobQueryPort · InterviewIntelligenceMetrics · SchedulerLockPort
           │
Adapters: AiPlatformInterviewAdapter · JPA repos · Profile/Job ACL · InMemory metrics
          DbSchedulerLockAdapter (ii_scheduler_locks)
```

## Core flows

### Question generation (deterministic)

```mermaid
sequenceDiagram
  participant C as Client
  participant S as II Service
  participant E as Deterministic Engine
  participant DB as Postgres
  C->>S: POST /questions/generate/{prepId}
  S->>DB: load profile/job snapshots via ACL
  S->>E: select(criteria)
  E-->>S: catalog questions
  S->>DB: save ii_questions
  S-->>C: GeneratedQuestionSetResponse
```

### Practice critique (AI, degradable)

```mermaid
sequenceDiagram
  participant C as Client
  participant S as II Service
  participant AI as ai-platform
  participant DB as Postgres
  C->>S: POST /practice/submit/{prepId}/{questionId}
  S->>DB: store practice answer
  S->>AI: critiquePracticeAnswer (failover)
  alt AI success
    AI-->>S: scores + feedback
  else AI down
    S-->>S: heuristic critique (LOW confidence)
  end
  S->>DB: update practice + audit
  S-->>C: PracticeEvaluationResponse
```

### Mock session

```mermaid
stateDiagram-v2
  [*] --> CREATED
  CREATED --> READY: questions frozen
  READY --> IN_PROGRESS: start
  IN_PROGRESS --> PAUSED: pause
  PAUSED --> IN_PROGRESS: resume
  IN_PROGRESS --> COMPLETED: all answered / complete
  PAUSED --> COMPLETED: complete
  CREATED --> CANCELLED: cancel
  READY --> CANCELLED: cancel
  IN_PROGRESS --> CANCELLED: cancel
  PAUSED --> CANCELLED: cancel
  READY --> EXPIRED: job
  IN_PROGRESS --> EXPIRED: job
  PAUSED --> EXPIRED: job
```

## Readiness formula

Version: `learning-readiness-1.0.0` (deterministic)

```
overall =
  0.20 * technicalKnowledge
+ 0.15 * communication
+ 0.15 * consistency
+ 0.20 * coverage
+ 0.20 * mockPerformance
+ 0.10 * practiceTrend
```

AI may only attach an **explanation** string; it must not invent numeric scores.

## Background jobs

| Job | Default cadence | Purpose | Multi-instance lock |
|-----|-----------------|---------|---------------------|
| Mock expiry | 30 min | Expire open sessions older than `mock-expiry-hours` | `ii.mock_expiry` |
| Readiness refresh | 2 h | Deterministic readiness recompute (no AI explanation) | `ii.readiness_refresh` |
| Learning refresh | 6 h | Deterministic stale plan rebuild (no AI assist) | `ii.learning_refresh` |

Disable: `app.interview-intelligence.jobs.enabled=false` (tests/default test profile).

Locks live in `ii_scheduler_locks` (Flyway V17). Domain events use platform `DomainEventPublisher` after successful writes.

## Metrics

`InterviewIntelligenceMetrics` / `InMemoryInterviewIntelligenceMetrics` counters:

- `ii.questions.generate.*`
- `ii.enrichment.*`
- `ii.model_answer.*`
- `ii.practice_critique.*` (+ `.heuristic`)
- `ii.mock.{action}.*`
- `ii.learning_plan.*`
- `ii.readiness.*`
- `ii.job.{name}.*`

## Reliability notes

- AI: retry/timeout/failover owned by **ai-platform**; II always has stub/heuristic fallbacks.
- Idempotency: practice `evaluate` no-ops if already scored; mock answer per item is unique.
- Transactions: one use-case per `@Transactional` method; jobs batch with per-row try/catch.
- Pagination: owner lists are capped by product usage; job queries use `PageRequest` limits.

## OpenAPI

See [openapi-interview-intelligence.yaml](openapi-interview-intelligence.yaml).
