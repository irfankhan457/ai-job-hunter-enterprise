# ADR 011: Application Management bounded context

## Status

Accepted

## Context

The platform needs a production application tracker that links a candidate profile, a job posting, and an optional resume optimization version, with full status workflow, interviews, recruiters, offers, rejections, withdrawals, timeline, activity, metrics, analytics, audit, versioning, and soft delete — without editing prior bounded contexts.

A legacy `applications` module already exists with a narrower model and the same REST prefix.

## Decision

1. Add **`backend/application-management`** as a hexagonal BC (Phase 12).  
2. **Do not modify** profile-intelligence, job-intelligence, resume-optimizer, ai-platform, or other previous modules.  
3. Validate links via public ports/services of those modules.  
4. Persist `am_*` tables (Flyway **V8**) with soft delete and status versioning.  
5. Expose Phase 12 REST contract under **`/api/v1/applications`** (canonical).  
6. **Migration (architecture remediation):** legacy `applications` controller moved to **`/api/v1/legacy/applications`** for backward compatibility; clients should migrate to application-management.  
7. Cross-BC reads use **local snapshots** on ports; ACL adapters map Profile Intelligence / Job Intelligence / Resume Optimizer models.

## Consequences

- **Positive:** Rich pipeline tracking aligned with new intelligence modules; explainable history; analytics hooks; no REST mapping collision.  
- **Negative:** Two application trackers coexist until legacy clients migrate.  
- **Follow-up:** Deprecate/remove legacy applications after traffic shift; wire cover-letter BC into `cover_letter_ref`.

## Alternatives considered

| Alternative | Why rejected |
|-------------|--------------|
| Extend legacy `applications` only | Mixed models; harder to attach optimizer/job-intelligence IDs cleanly without rewrites |
| Different path `/application-management` | Violates Phase 12 REST contract |
| Modify prior modules for FK constraints | Violates “do not modify previous modules” |
