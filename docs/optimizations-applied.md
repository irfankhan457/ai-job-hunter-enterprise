# Optimizations Applied

**Role:** Performance Engineer  
**Date:** 2026-07-31  
**Policy:** Safe-only changes (additive indexes, batching, query reduction, AI call bounding). No feature work.

---

## Summary

| # | Change | Safety | Impact |
|---|--------|--------|--------|
| 1 | Flyway `V9__performance_indexes.sql` | Additive indexes | Faster list/match/history filters |
| 2 | Hibernate JDBC batch + ordered inserts/updates | Config only | Faster bulk match inserts |
| 3 | Gen-2 match: score all, AI explain **top-K** | Default K=5 | AI latency O(K) not O(n) |
| 4 | Gen-2 bulk soft-delete matches (JPQL) | Same semantics | 1 UPDATE vs N deletes |
| 5 | Gen-2 `saveMatches` / `saveAll` | Same semantics | Batched inserts |
| 6 | Gen-2 `listMatches` batch job load | Same API | Eliminates N+1 |
| 7 | Gen-1 matching `saveAll` | Same semantics | Batched inserts |
| 8 | Gen-1 LLM cap counted by AI calls | Same bound intent | Clear max 5 AI calls |
| 9 | Config `app.job-intelligence.ai.explain-top-k` | Optional env override | Ops tunability |
| 10 | JPQL entity name fix `JiJobMatch` | Correctness | Soft-delete works with dual stacks |

---

## 1. Database indexes (V9)

**File:** `backend/app/src/main/resources/db/migration/V9__performance_indexes.sql`

Indexes for:

- Job intelligence jobs by tenant + created_at  
- Job matches by profile + priority / rank  
- Resume optimizer by owner  
- Application management by optimization id + status/updated  
- Candidate intelligence analyses by profile  
- Resume parse by document  
- Unread notifications  

All `IF NOT EXISTS`, no data mutation.

---

## 2. Hibernate batching

**File:** `backend/app/src/main/resources/application.yml`

```yaml
spring.jpa.properties.hibernate.jdbc.batch_size: 50
spring.jpa.properties.hibernate.order_inserts: true
spring.jpa.properties.hibernate.order_updates: true
spring.jpa.properties.hibernate.batch_versioned_data: true
```

Works with `saveAll` on match rematch paths.

---

## 3–6. Gen-2 job-intelligence match pipeline

**Files:**

- `JobIntelligenceApplicationService.java` — two-phase match; top-K AI; batch list  
- `JobRepositoryPort.java` / `JobRepositoryAdapter.java` — `findJobsByIds`, `saveMatches`, bulk delete  
- `SpringDataJobPostingRepository.java` — `findByTenantIdAndIdInAndDeletedAtIsNull`  
- `SpringDataJobMatchRepository.java` — `softDeleteByProfile` on entity `JiJobMatch`  
- Unit test constructor updated for `aiExplainTopK`

**Behavior:**

1. Load active jobs once.  
2. Soft-delete existing matches for profile in one statement.  
3. Deterministic score every job (no AI).  
4. Sort by priority; call AI explain for top K only.  
5. `saveAll` matches; respond with job data already in memory.  
6. List path: load matches, then one batch job fetch by ids.

**Config:**

```yaml
app.job-intelligence.ai.explain-top-k: ${JOB_INTELLIGENCE_AI_EXPLAIN_TOP_K:5}
```

---

## 7–8. Gen-1 matching batch save

**Files:**

- `JobMatchRepositoryPort.saveAll`  
- `JobMatchRepositoryAdapter`  
- `MatchingApplicationService` — accumulate then `saveAll`; empty short-circuit; LLM call counter  

Preserves min-score filter and optional LLM (still max 5 explanations when enabled).

---

## Pre-existing good practices (unchanged, noted)

| Practice | Location |
|----------|----------|
| `open-in-view: false` | `application.yml` |
| Virtual threads | `spring.threads.virtual.enabled` |
| Profile multi-bag SUBSELECT + BatchSize | Gen-1 profile + profile-intelligence |
| Gen-1 list matches already uses `findByIds` | `MatchingApplicationService` |
| AI retry / failover / HTTP timeouts | `ai-platform` |
| Resume parse duration metadata + &lt;500 ms unit check | `resume-parser` |
| Matching LLM off by default | `app.matching.llm-explanations-enabled` |

---

## Verification

```text
mvn -pl matching,job-intelligence -am test
  -Dtest=JobIntelligence*,Matching*,JobMatch*,JobNormalization*
  -Dsurefire.failIfNoSpecifiedTests=false
→ BUILD SUCCESS
```

- Job intelligence unit + H2 IT green (including soft-delete entity name).  
- Matching unit tests green.  
- Flyway Testcontainers skipped when Docker unavailable (expected).

---

## Explicitly not changed

- API request/response shapes  
- Dual Gen-1 / Gen-2 product behavior beyond latency/batching  
- Moving AI calls outside transactions  
- Thread-pool redesign for orchestrator  
- Pagination of job catalogs  
- Streaming PDF parse  

---

## Follow-up for ops

1. Deploy migration **V9** to Postgres environments that already have V1–V8.  
2. Optionally set `JOB_INTELLIGENCE_AI_EXPLAIN_TOP_K` (e.g. 3 for cost, 10 for richer UX).  
3. Monitor Hikari active connections under concurrent match+AI load.  
4. After data volume grows, re-`EXPLAIN` match list queries.

---

## Related reports

- [performance-report.md](./performance-report.md)  
- [database-report.md](./database-report.md)
```
