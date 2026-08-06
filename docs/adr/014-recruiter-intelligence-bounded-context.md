# ADR 014: Recruiter Intelligence bounded context

## Status

Accepted

## Context

Phase 16.2 requires a first-class **recruiter relationship** capability (contacts, timeline, follow-ups, favorites, AI brief) without overloading Application Management recruiter free-text fields. Integrations must use Gen-2 ACL ports and **ai-platform-only** LLM access.

## Decision

1. Add **`backend/recruiter-intelligence`** as a Maven hexagonal module.  
2. Own aggregates/tables under prefix **`ri_*`**, Flyway **V19**.  
3. Integrate with Company Intelligence, Application Management, and Profile Intelligence **only via infrastructure ACL adapters**.  
4. Generate recruiter summary + communication insights exclusively through **ai-platform**.  
5. Soft-delete contacts/notes; owner-scoped mutations; optional company association validated via Company Intelligence.  
6. Expose REST under `/api/v1/recruiter-intelligence/**`.

## Consequences

- **Positive:** Canonical recruiter CRM; auditable AI; reusable links for email automation later.  
- **Negative:** Application Management recruiter string fields remain for backward compatibility (no auto-sync in this phase).  
- **Follow-up:** Optional sync from AM recruiter fields; Angular UI slice.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Extend Application Management only | Mixes application workflow with contact CRM |
| Store recruiters only on Company BC | Recruiters span multiple companies over time |
| Direct provider LLM calls | Violates ai-platform boundary |
