# ADR 012: Interview Intelligence bounded context

## Status

Accepted (Phase 13 Parts 1–9; Phase 14.1 audit hardening)

## Context

Candidates need structured interview preparation: deterministic question banks, optional AI enrichment, model answers, practice critique, timed mock sessions, skill-gap driven learning plans, and readiness scoring — without coupling domain logic to LLM vendor SDKs.

Multi-instance deployments must not run the same maintenance job concurrently on every replica, and scheduled maintenance must not spend AI budget on optional explanations.

## Decision

1. Add **`backend/interview-intelligence`** as a hexagonal BC (`ii_*` tables, Flyway V10–V17).  
2. **Deterministic first**: question generation never requires AI; AI only enriches, answers, critiques, and explains.  
3. All generative AI goes through **`ai-platform`** (`AIChatGateway`, prompt registry/versioning, failover, audit, tokens).  
4. Cross-BC reads use **snapshot ports** (`ProfileQueryPort`, `JobQueryPort`) with ACL adapters.  
5. REST base path: **`/api/v1/interview-intelligence/**`**.  
6. Production hardening (Part 9): scheduled maintenance jobs (mock expiry, readiness refresh, learning refresh), in-memory metrics counters, composite indexes, batch mock-answer loads.  
7. **Multi-instance job coordination (14.1):** DB lease locks in `ii_scheduler_locks` via `SchedulerLockPort` / `DbSchedulerLockAdapter`. Each scheduled job acquires a named lock before calling maintenance services; peers skip when the lease is held.  
8. **Domain events (14.1):** reuse platform `DomainEventPublisher` / `SpringDomainEventPublisher` (same mechanism as Applications BC). Aggregates register events; application services call `publishAll` / `publish` after successful persistence. No second event bus.  
9. **Scheduled AI cost control (14.1):** scheduled readiness and learning refresh pass `allowAi=false` / `withAiExplanation=false` so only deterministic scoring and plan rebuild run. User-triggered APIs keep default AI-enabled paths.  
10. **ArchUnit ACL (14.1):** application + domain packages must not depend on foreign Gen-2 BCs (including `aiplatform`); infrastructure adapters remain the anti-corruption layer.

## Consequences

- **Positive:** Safe degradation when AI is down; cost-bounded top-K AI; clear lifecycle for mocks; auditable prompts; single job execution across replicas; no silent dead domain events; lower scheduled AI spend.  
- **Negative:** Synchronous AI paths can be latency-heavy for large top-K; lease locks are best-effort (expired leases can be stolen; no distributed consensus).  
- **Follow-up:** Angular UI; optional Micrometer export.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| AI generates full question bank | Unbounded cost; poor offline story |
| Direct OpenAI SDK in II module | Violates ai-platform rule |
| Microservices per interview feature | Premature split for modular monolith |
| ShedLock / Redis job lock | Extra dependency; DB lease reuses existing persistence stack |
| Separate II event bus | Would invent a second mechanism vs platform `DomainEventPublisher` |
| AI on every scheduled refresh | Unnecessary token cost for background recompute |
