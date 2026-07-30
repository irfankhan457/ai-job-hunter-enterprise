# ADR 009: Job Intelligence bounded context

## Status

Accepted

## Context

The platform needs a dedicated job understanding and recommendation layer that can normalize free-text postings, score candidates, and explain matches without coupling to the legacy `jobs` module or calling LLM vendors directly.

## Decision

1. Add **`backend/job-intelligence`** as a hexagonal bounded context.  
2. **Do not modify** profile-intelligence, candidate-intelligence, or ai-platform source in this phase.  
3. Ingest jobs via REST, run **deterministic extraction** (skills, salary, remote, visa, seniority, family), then optional **AI classification** through ai-platform.  
4. Match profiles by loading Profile Intelligence data and scoring with an explainable engine; rank by priority score.  
5. Detect duplicates via **tenant-scoped content hash**.  
6. Persist jobs, matches, and AI audits (`ji_*`, Flyway V6).  

## Consequences

- **Positive:** Clear recommendation BC; offline-capable core scoring; auditable AI.  
- **Negative:** Temporary coexistence with legacy `jobs` / `matching` modules until consolidation.  
- **Follow-up:** Optional bridge from legacy job postings into `ji_jobs`.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Extend legacy `jobs` module only | Mixed ingestion + intelligence concerns |
| LLM-only matching | Non-deterministic, expensive, hard to test offline |
| Direct OpenAI calls | Violates ai-platform boundary |
