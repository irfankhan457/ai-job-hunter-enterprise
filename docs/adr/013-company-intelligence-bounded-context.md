# ADR 013: Company Intelligence bounded context

## Status

Accepted

## Context

Phase 16 product enhancements require a first-class **company research** capability (profiles, culture, hiring signals, AI brief, watchlist, notes) without coupling Interview Intelligence or Application Management to ad-hoc company JSON fields. Integration must respect Gen-2 hexagonal rules and **ai-platform-only** LLM access.

## Decision

1. Add **`backend/company-intelligence`** as a Maven module (hexagonal Gen-2 dialect).  
2. Own aggregates: `CompanyProfile`, notes, watchlist, job/application link tables (`co_*`, Flyway **V18**).  
3. Integrate with Profile Intelligence, Job Intelligence, and Application Management **only via ACL ports** in infrastructure.  
4. Generate company summary, risk assessment, and hiring insights exclusively through **ai-platform** (`CompanyIntelligenceAIPort`).  
5. Soft-delete company profiles and notes; owner-scoped mutations; tenant isolation on all queries.  
6. Expose REST under `/api/v1/company-intelligence/**`.

## Consequences

- **Positive:** Clear company BC; auditable AI; reusable links for future cover letter / interview enrichment.  
- **Negative:** Company data is not yet auto-synced from job `company` string (manual create/link).  
- **Follow-up:** Optional bridge from Job Intelligence company name → CompanyProfile; UI in a later Angular slice.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Embed company fields only on Interview Prep | Not reusable across applications/cover letters |
| Extend Job Intelligence with company CRM | Mixed job posting + research concerns |
| Direct OpenAI from this module | Violates ai-platform boundary |
