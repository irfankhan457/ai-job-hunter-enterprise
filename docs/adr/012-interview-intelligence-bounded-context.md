# ADR 012: Interview Intelligence bounded context

## Status

Accepted (Phase 13 Parts 1–9)

## Context

Candidates need structured interview preparation: deterministic question banks, optional AI enrichment, model answers, practice critique, timed mock sessions, skill-gap driven learning plans, and readiness scoring — without coupling domain logic to LLM vendor SDKs.

## Decision

1. Add **`backend/interview-intelligence`** as a hexagonal BC (`ii_*` tables, Flyway V10–V16).  
2. **Deterministic first**: question generation never requires AI; AI only enriches, answers, critiques, and explains.  
3. All generative AI goes through **`ai-platform`** (`AIChatGateway`, prompt registry/versioning, failover, audit, tokens).  
4. Cross-BC reads use **snapshot ports** (`ProfileQueryPort`, `JobQueryPort`) with ACL adapters.  
5. REST base path: **`/api/v1/interview-intelligence/**`**.  
6. Production hardening (Part 9): scheduled maintenance jobs (mock expiry, readiness refresh, learning refresh), in-memory metrics counters, composite indexes, batch mock-answer loads.

## Consequences

- **Positive:** Safe degradation when AI is down; cost-bounded top-K AI; clear lifecycle for mocks; auditable prompts.  
- **Negative:** Synchronous AI paths can be latency-heavy for large top-K; jobs are single-instance friendly (need leader election for multi-node later).  
- **Follow-up:** Angular UI; optional Micrometer export; distributed job locks.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| AI generates full question bank | Unbounded cost; poor offline story |
| Direct OpenAI SDK in II module | Violates ai-platform rule |
| Microservices per interview feature | Premature split for modular monolith |
