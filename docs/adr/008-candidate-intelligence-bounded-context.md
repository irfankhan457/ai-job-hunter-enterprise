# ADR 008: Candidate Intelligence bounded context

## Status

Accepted

## Context

Deterministic resume parsing yields structured data, but career understanding (normalization, role/domain, scores, narrative, ATS keywords) needs a dedicated analysis layer. AI enrichment must not bypass the provider-neutral `ai-platform`, and the resume parser must remain pure text extraction.

## Decision

1. Create **`backend/candidate-intelligence`** as a hexagonal module.  
2. **Do not modify** profile-intelligence, resume-parser, or ai-platform sources in this phase.  
3. Load profiles only through **Profile Intelligence** public APIs.  
4. Call LLMs only through **`AIChatGateway` + PromptRegistry** in ai-platform.  
5. Keep a **deterministic analysis engine** so quality scores and classifications work without cloud keys; AI optionally enriches summary/explanation.  
6. Persist reports and AI audit rows (`ci_*`, Flyway V5).  
7. Expose REST under `/api/v1/candidate-intelligence`.

## Consequences

- **Positive:** Clear separation of parse vs intelligence; offline-capable core; auditable AI usage.  
- **Negative:** Dual narrative paths (deterministic + AI) may diverge slightly.  
- **Follow-up:** Optional batch re-analysis; feed scores into matching.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Put intelligence inside resume-parser | Couples extraction to AI/career rules |
| Call OpenAI from this module | Violates ai-platform boundary |
| Pure LLM-only analysis | Non-deterministic, fails offline, harder tests |
