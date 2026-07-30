# ADR 010: Resume Optimizer bounded context

## Status

Accepted

## Context

Candidates need job-specific resume improvements (ATS keywords, summary, bullets, scores) without corrupting the canonical Profile Intelligence record, and without modules calling LLM vendor SDKs directly.

## Decision

1. Add **`backend/resume-optimizer`** as a hexagonal bounded context (Phase 11).  
2. **Do not modify** profile-intelligence, job-intelligence, candidate-intelligence, ai-platform, or other existing modules in this phase.  
3. Load profiles via Profile Intelligence application service; load jobs via Job Intelligence `JobRepositoryPort`.  
4. Run a **deterministic optimization + scoring pipeline**, then optional **AI enrichment** through `AIChatGateway` and versioned prompt `resume.optimizer.enrich@1.0.0`.  
5. Persist **snapshots** with version numbers, change reports, dual scores, export payloads, metrics, and AI audits (`ro_*`, Flyway V7).  
6. Support **history** and **rollback** (status flag only); never write optimized content back to profile tables.  
7. Export via abstraction (`JSON` / `MARKDOWN` / `TEXT`).

## Consequences

- **Positive:** Safe optimization experiments; explainable diffs; offline-testable core scoring; auditable AI.  
- **Negative:** Optimized content lives only in resume-optimizer storage until a future “apply to profile” feature is designed.  
- **Follow-up:** Optional user-approved apply-to-profile workflow; PDF export via document-platform.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Write optimized fields into profile-intelligence | Violates “do not overwrite original profile” |
| LLM-only rewrite of entire resume | Non-deterministic, harder to explain/test, costly |
| Direct provider SDK calls | Violates ai-platform boundary |
| Extend profile-intelligence with optimize endpoints | Couples BC concerns; harder isolation |
