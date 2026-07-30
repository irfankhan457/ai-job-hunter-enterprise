# Database Report

**Role:** Performance Engineer  
**Scope:** Flyway schema, indexes, soft-delete patterns, write paths  
**Date:** 2026-07-31

---

## Ownership

| Environment | Schema owner | Hibernate |
|-------------|--------------|-----------|
| local / docker / prod | **Flyway** (`classpath:db/migration`) | `ddl-auto: validate` |
| test profile | Hibernate | `create-drop` on H2; Flyway **disabled** |

---

## Migration inventory

| Version | Location | Content |
|---------|----------|---------|
| **V1** | `backend/app/.../V1__init_schema.sql` | Gen-1: tenants, users, profiles, jobs, matches, applications, AI usage, notifications, billing |
| **V2** | `profile-intelligence/.../V2__profile_intelligence_schema.sql` | `pi_*` profiles + child tables + indexes |
| **V3** | `document-platform/.../V3__document_platform_schema.sql` | Document store / audit |
| **V4** | `resume-parser/.../V4__resume_parser_schema.sql` | `rp_parse_results` |
| **V5** | `candidate-intelligence/.../V5__candidate_intelligence_schema.sql` | `ci_analyses`, `ci_ai_audit` |
| **V6** | `job-intelligence/.../V6__job_intelligence_schema.sql` | `ji_jobs`, `ji_job_matches`, `ji_ai_audit` |
| **V7** | `resume-optimizer/.../V7__resume_optimizer_schema.sql` | Optimizer history |
| **V8** | `application-management/.../V8__application_management_schema.sql` | `am_applications` + timeline/activity/audit/analytics |
| **V9** | `backend/app/.../V9__performance_indexes.sql` | **Additive performance indexes only** |

Flyway discovers all `db/migration` resources on the application classpath (app module + BC JARs).

---

## Index coverage by hot path

### Gen-1 (V1)

| Index | Supports |
|-------|----------|
| `idx_users_tenant` | User list by tenant |
| `idx_refresh_tokens_user` | Token rotation |
| `idx_profiles_tenant` | Profile ownership |
| `idx_profile_skills_profile` / work / education | Child bag loads |
| `idx_jobs_tenant_active`, `idx_jobs_tenant_external`, `idx_jobs_title` | Job list / dedupe / search |
| `idx_matches_profile_score` | Match ranking |
| `idx_applications_user_stage` | Pipeline filters |
| `idx_app_events_app` | Timeline |
| `idx_gen_docs_user` | Document history |
| `idx_notifications_user` | Notification feed |
| `idx_ai_usage_tenant_created` | Quota / usage |

### Gen-2 BC schemas (V2–V8)

Each BC ships partial indexes (`WHERE deleted_at IS NULL`) for tenant/owner/profile/status filters. Examples:

- **JI:** `idx_ji_jobs_tenant`, content-hash unique `(tenant_id, content_hash)`, matches by profile score  
- **AM:** owner, profile, job, status, follow-up  
- **RO / CI / RP:** owner and profile/document scoped indexes  

### Performance pass (V9)

| Index | Table | Intent |
|-------|-------|--------|
| `idx_ji_jobs_tenant_created` | `ji_jobs` | Recency-ordered active job list |
| `idx_ji_matches_profile_priority` | `ji_job_matches` | Priority-ordered match reads |
| `idx_ji_matches_profile_rank` | `ji_job_matches` | Rank-ordered list (`listMatches`) |
| `idx_ro_opt_owner` | `ro_optimizations` | Owner history |
| `idx_am_app_optimization` | `am_applications` | Link by resume optimization id |
| `idx_am_app_status_updated` | `am_applications` | Status board / dashboard |
| `idx_ci_analyses_profile_created` | `ci_analyses` | Latest analysis per profile |
| `idx_rp_parse_document_created` | `rp_parse_results` | Latest parse per document |
| `idx_notifications_user_unread` | `notifications` | Unread feed |

All V9 indexes use `CREATE INDEX IF NOT EXISTS` and are **non-destructive**.

---

## Write-path patterns

| Operation | Pattern | Performance notes |
|-----------|---------|-------------------|
| Gen-2 rematch | Bulk JPQL soft-delete + `saveAll` | One UPDATE for deletes; JDBC batch inserts (batch_size 50) |
| Gen-1 rematch | Bulk hard-delete JPQL + `saveAll` | Hard delete is intentional Gen-1 semantics |
| Soft delete elsewhere | Entity field `deleted_at` | Prefer bulk JPQL for multi-row paths |
| Audits | Single-row insert | Acceptable |

Hibernate batching (app `application.yml`):

```yaml
hibernate.jdbc.batch_size: 50
hibernate.order_inserts: true
hibernate.order_updates: true
hibernate.batch_versioned_data: true
```

---

## Multi-tenancy & soft delete

- Shared schema; **every query must scope `tenant_id`**.
- Soft-deleted rows filtered with `deleted_at IS NULL` in repository methods and partial indexes.
- Unique constraints (e.g. `uq_ji_jobs_tenant_hash`, `uq_ji_match_profile_job`) enforce integrity; soft-delete re-match must clear active rows first (bulk soft-delete).

---

## Connection pool

| Setting | Value |
|---------|-------|
| Pool name | `aijh-pool` |
| Max size | 20 |
| Min idle | 2 |
| Driver | PostgreSQL (runtime); H2 (tests) |

Pool size is adequate for virtual-thread servlet model with mostly short DB work; long AI-in-TX calls are the main risk to pool exhaustion under load (mitigated by top-K AI).

---

## Recommendations (not applied)

1. Run `EXPLAIN ANALYZE` on Postgres after V9 for match list / job list under realistic data volumes.  
2. Consider `BRIN` or partitioning only if `ji_ai_audit` / analytics grow unbounded.  
3. Add covering indexes only after measured sequential scans (avoid index bloat).  
4. Document V9 in ops runbooks when applying to environments that already ran V1–V8.

---

## Related

- Ops guide: [database.md](./database.md)  
- Performance findings: [performance-report.md](./performance-report.md)  
- Code changes: [optimizations-applied.md](./optimizations-applied.md)
```
