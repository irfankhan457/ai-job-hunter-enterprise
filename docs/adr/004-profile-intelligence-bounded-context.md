# ADR 004: Profile Intelligence bounded context

## Status

Accepted

## Context

The platform needs a **canonical candidate profile** for future intelligence features (matching enrichment, MCP tools, orchestration), while an existing simpler `profile` module already serves `/api/v1/profiles/me` for day-one product flows.

Requirements include rich structured data (skills, experience, education, certifications, projects, languages, social links, resume *metadata*), optimistic locking, business versioning, and clear modular boundaries without resume parsing or AI in this phase.

## Decision

1. Introduce a **new Maven module** `profile-intelligence` as a dedicated bounded context.  
2. **Do not modify** agent modules (`agent-runtime`, `agent-orchestrator`, `agent-tools`) or rewrite the legacy `profile` module in this phase.  
3. Persist to **`pi_*` tables** via Flyway `V2` to avoid colliding with legacy `candidate_profiles`.  
4. Expose REST under **`/api/v1/profile`** (singular) to keep API namespaces distinct.  
5. Use **hexagonal packaging**: application ports, JPA adapter, REST adapter; aggregate root `CandidateProfile`.  
6. Support **dual versioning**: JPA `@Version` (`row_version`) + business `profile_version` with snapshot history.  
7. Soft-delete only; tenant-scoped access with candidate ownership checks.

## Consequences

- **Positive:** Clean evolution path for intelligence features; safe coexistence with legacy profile; testable domain; production locking/audit.  
- **Negative:** Temporary dual profile models until a later unification/migration ADR.  
- **Follow-up:** Optional bridge implementing `ProfileQueryPort` from intelligence; eventual deprecation of legacy profile tables.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Extend legacy `candidate_profiles` only | Risky multi-bag schema churn; couples intelligence to older API |
| Replace legacy profile now | Out of scope; breaks existing ITs and product APIs |
| Microservice | Operational cost not justified at current scale |
