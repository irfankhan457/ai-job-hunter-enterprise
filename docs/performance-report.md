# Performance Report

**Role:** Performance Engineer  
**Scope:** AI Job Hunter Enterprise (backend modular monolith)  
**Date:** 2026-07-31  
**Constraint:** Optimize only where safe (no feature changes, no API contract breaks)

---

## Executive summary

The Gen-2 match/list path was the primary latency and write-amplification hotspot. Safe optimizations were applied for:

| Area | Status |
|------|--------|
| Flyway migrations / indexes | Audited; additive `V9` indexes applied |
| N+1 queries | Gen-2 `listMatches` batched; Gen-1 list already batched |
| JPA mappings | LAZY + SUBSELECT/BatchSize on multi-bag profiles |
| Transactions | Service-level `@Transactional`; `open-in-view: false` |
| Memory | No large in-memory caches; parse loads full bytes (acceptable for resume sizes) |
| Thread pools | Virtual threads enabled; orchestrator uses bounded-timeout cached pools |
| Startup | Flyway + JPA validate on boot; IT context ~15–22s on H2 (module scoped) |
| REST latency | Improved on match/list hot paths via batch DB + top-K AI |
| Resume parsing | Deterministic pipeline; unit target &lt; 500 ms for long TXT |
| AI request latency | Top-K explain bound (default 5); HTTP timeout + retry/failover already present |

**Verification:** `mvn -pl matching,job-intelligence -am test` with filtered unit/H2 suites → **BUILD SUCCESS**.

---

## Checklist results

### 1. Flyway migrations

| Version | Module | Purpose |
|---------|--------|---------|
| V1 | `app` | Gen-1 baseline schema + seed indexes |
| V2–V8 | BC jars (`profile-intelligence` … `application-management`) | Gen-2 tables + per-table indexes |
| V9 | `app` | Cross-cutting **performance indexes** (additive, `IF NOT EXISTS`) |

**Findings**

- Schema ownership: Flyway in local/docker/prod; Hibernate `ddl-auto: validate`.
- Test profile: Flyway off, H2 `create-drop` (expected).
- Migrations are forward-only and PostgreSQL-oriented (partial indexes used where useful).
- Module migrations ship on the classpath via dependent JARs under `classpath:db/migration`.

**Risk residual:** Partial indexes are PostgreSQL-native; H2 ITs do not exercise V9 (Flyway disabled). Validate V9 once against Postgres in a shared environment.

---

### 2. Database indexes

See [database-report.md](./database-report.md) for the full inventory.

**Hot-path coverage after V9**

- `ji_jobs (tenant_id, created_at DESC)` — list active jobs  
- `ji_job_matches (tenant_id, profile_id, rank_position|priority_score)` — list/rank matches  
- `ro_optimizations`, `am_applications`, `ci_analyses`, `rp_parse_results`, unread `notifications`

---

### 3. N+1 queries

| Path | Before | After / status |
|------|--------|----------------|
| Gen-2 `listMatches` | 1 query per job id | **Fixed:** `findJobsByIds` / `IN` batch |
| Gen-2 `matchProfile` re-match | Per-row soft-delete + per-row `save` | **Fixed:** bulk soft-delete JPQL + `saveAll` |
| Gen-1 matching `list` | Already `jobQueryPort.findByIds` | OK |
| Gen-1 matching `run` | Per-match `save` | **Fixed:** `saveAll` + JDBC batch |
| Profile multi-bag load | Multi-bag fetch risk | LAZY + `@Fetch(SUBSELECT)` + `@BatchSize` (no multi-bag EntityGraph) |
| AM dashboard | Single list load, in-memory aggregates | OK for tenant-scale; not N+1 |

---

### 4. JPA mappings

- Distinct entity names for dual stacks (`JiJobMatch` vs Gen-1 `JobMatch`) — prevents metamodel collisions.
- Soft-delete JPQL uses entity name `JiJobMatch` (required; class simple name is not the Hibernate entity name).
- Collections default LAZY; profile aggregates use SUBSELECT to avoid cartesian products.
- `spring.jpa.open-in-view: false` — no request-scoped lazy surprises outside transactions.

---

### 5. Transactions

- Application services use `@Transactional` / `readOnly = true` on queries.
- Gen-2 match soft-delete uses `@Modifying` + `clearAutomatically` / `flushAutomatically`.
- Domain events (legacy applications) use `AFTER_COMMIT` + `REQUIRES_NEW` where applicable.
- **Note:** Long AI calls inside a write transaction hold the DB connection for the duration of HTTP AI work (top-K reduces impact). Deferred optimization (score/persist then AI outside TX) left **out of scope** as higher risk.

---

### 6. Memory usage

| Component | Observation |
|-----------|-------------|
| Hikari pool | `maximum-pool-size: 20`, `minimum-idle: 2` |
| Resume parse | Full document into `byte[]` then text — fine for typical resumes; not streaming PDF text |
| Match batch | Holds all active jobs + scored matches in memory — OK for hundreds of jobs; not for tens of thousands without pagination |
| AI platform | No response body caching |

No unsafe large-cache introduction.

---

### 7. Thread pools

| Component | Design |
|-----------|--------|
| Spring Boot | `spring.threads.virtual.enabled: true` |
| Agent orchestrator parallel engine | Cached thread pool with named threads + per-node timeouts |
| Timeout manager | Cached pool for timeout wrappers |
| AI HTTP | Blocking `HttpClient.send` with connect (10s) + request timeout |

**Not changed:** Orchestrator pools are acceptable for bounded agent workloads; virtual threads on the servlet layer cover REST concurrency.

---

### 8. Startup time

- Full app: Flyway migrate + JPA validate + multi-module component scan.
- Module H2 ITs observed ~15–22 s context start (includes security, JPA, web).
- No unsafe lazy-init or deferred Flyway applied (would risk runtime schema drift).

---

### 9. REST latency (hot paths)

| Endpoint class | Dominant cost | Mitigation applied |
|----------------|---------------|--------------------|
| Gen-2 match profile | O(n) AI + O(n) inserts | Deterministic score all → AI **top-K** → `saveAll` |
| Gen-2 list matches | N job lookups | Batch `findJobsByIds` |
| Gen-1 match run | O(n) inserts + optional LLM | `saveAll` + LLM cap 5 |
| CRUD/list (profile, apps) | Indexed tenant/owner queries | V9 + existing V2–V8 indexes |

---

### 10. Resume parsing performance

- Pipeline: extract → normalize → sections → entities → confidence; records `durationMs`.
- Unit assertion: long TXT parse **&lt; 500 ms** (excludes upload/network/DB).
- I/O: Document Platform stream fully read once; no double-parse of bytes.
- **Not optimized further:** PDFBox/POI are inherently heavier; streaming extract would be a larger change.

---

### 11. AI request latency

| Control | Behavior |
|---------|----------|
| Gen-2 `app.job-intelligence.ai.explain-top-k` (default **5**) | Bounds AI explain calls per match batch |
| Gen-1 matching | LLM only if enabled + score ≥ 50 + max 5 calls |
| AI platform | Retry with backoff, failover provider, HTTP timeouts |
| Config | `AI_TIMEOUT_SECONDS` / provider `configuration.timeout()` |

Stub providers keep ITs and local flows free of network latency.

---

## Residual risks / deferred (not applied — safety)

1. **AI outside transaction** — reduces connection hold time; needs careful consistency.
2. **Pagination of active jobs** — needed only at very large tenant job counts.
3. **Streaming PDF extract** — larger pipeline change.
4. **Orchestrator cached pools → virtual threads** — optional; not required for REST path.
5. **AM dashboard SQL aggregates** — only when application volumes grow large.

---

## Related documents

- [Database report](./database-report.md)
- [Optimizations applied](./optimizations-applied.md)
- [Database ops](./database.md)
- [Resume parser](./resume-parser.md)
```
