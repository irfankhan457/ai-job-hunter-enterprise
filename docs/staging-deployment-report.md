# Staging Deployment Report — Release Candidate Validation

**Role:** Principal DevOps / SRE / Release Manager  
**Date:** 2026-07-31  
**RC under test:** `v1.0.0-rc.1` (artifact `1.0.0`)  
**Environment:** Docker Compose on Windows + Docker Desktop (real local staging)  
**AI mode:** **stub providers** (no production XAI keys)  

**Scope:** Deploy and validate only. No features, no architecture redesign, no business-logic refactors.

---

## 1. Final recommendation

# RELEASE CANDIDATE READY

| Choice | |
|--------|--|
| NOT READY | |
| **RELEASE CANDIDATE READY** | **Selected** |
| PRODUCTION READY | |

**Recommended version tag for promotion pipeline:**

# **v1.0.0**

(Promote from `v1.0.0-rc.1` after this staging evidence is retained and org gates — secrets, TLS, real AI keys, backup — are signed.)

**Why not PRODUCTION READY yet:** dual Gen-1/Gen-2 surface, document virus/encryption still no-op by default, staging used stub AI, OpenAPI disabled on docker profile, Postgres host port remapped (5433) due to host conflict, full multi-tenant load not measured.

---

## 2. Staging environment

| Service | Image / role | Host ports | Final health |
|---------|--------------|------------|--------------|
| `aijh-postgres` | postgres:16-alpine | **5433→5432** | **healthy** |
| `aijh-redis` | redis:7-alpine (AUTH) | 6379 | **healthy** |
| `aijh-backend` | jobfindergrokagent-backend | 8080 | **healthy** |
| `aijh-frontend` | jobfindergrokagent-frontend (Angular nginx) | 4200 | **healthy** (HTTP 200) |

Network: compose default bridge. Volumes: `.data/postgres`, `.data/redis`.

---

## 3. Smoke test results

### Gen-2 business journey (primary)

| # | Step | Result | Notes |
|---|------|--------|-------|
| 1 | User register / login | **PASS** | JWT issued |
| 2–3 | Resume upload / document stored | **PASS** | `POST /api/v1/documents` |
| 4–5 | Resume parsed / profile created | **PASS** | parse + `syncProfile=true` |
| 6 | Candidate Intelligence | **PASS** | stub AI |
| 7 | Job imported (JI) | **PASS** | |
| 8 | Job matching | **PASS** | top-K stub explain |
| 9 | Resume optimization | **PASS** | requires `Content-Type: application/json` |
| 10 | Application created (Gen-2) | **PASS** | |
| 11 | Dashboard retrieval | **PASS** | |
| 12 | Logout | **PASS** | |

### Gen-1 automated smoke

| Script | Result |
|--------|--------|
| `scripts/smoke-api.ps1` | **PASS** (legacy applications path) |

### API / health

| Check | Result |
|-------|--------|
| `GET /actuator/health` | UP |
| `GET /actuator/health/readiness` | UP |
| `GET /actuator/health/liveness` | UP |
| Frontend `:4200` | HTTP 200 |
| OpenAPI (docker profile) | Disabled by design |
| Auth failures | 401 on bad login |
| Rate limit | Configured; not hit at 5 attempts (limits higher in staging .env) |

---

## 4. Startup time

| Event | Time |
|-------|------|
| First cold start (after Flyway V1–V9 migrate) | **~59.4 s** (`Started AiJobHunterApplication in 59.443 seconds`) |
| Backend restart → healthy | **~40 s** |
| Subsequent start (schema already at V9) | Flyway validate ~0.15 s; app healthy within ~40–60 s window |

---

## 5. Resource usage (idle, post-smoke)

| Container | CPU | Memory |
|-----------|-----|--------|
| aijh-backend | ~0.4% | **~540 MiB** |
| aijh-postgres | ~0% | ~29 MiB |
| aijh-frontend | ~0% | ~11 MiB |
| aijh-redis | ~4% | ~11 MiB |

Connection pool: Hikari `aijh-pool` max 20 (config). Virtual threads enabled. Within k8s example limits (1 Gi memory).

---

## 6. Database / Flyway

| Version | Description | Success |
|---------|-------------|---------|
| 1 | init schema | t |
| 2 | profile intelligence schema | t |
| 3 | document platform schema | t |
| 4 | resume parser schema | t |
| 5 | candidate intelligence schema | t |
| 6 | job intelligence schema | t |
| 7 | resume optimizer schema | t |
| 8 | application management schema | t |
| 9 | performance indexes | t |

- Public tables after migrate: **46**  
- Restart migration: **Successfully validated 9 migrations**; current version **9**; history count remains **9** (no re-apply)  
- Postgres restart: data retained; Flyway count stable  

---

## 7. Failure recovery

| Scenario | Result |
|----------|--------|
| Backend container restart | Healthy again; readiness UP |
| Redis restart | Healthy; backend health remains UP |
| PostgreSQL restart | Accepts connections; Flyway history intact; readiness UP after pool reconnect |
| Application restart + Flyway | Validate only; no schema corruption |
| Full `docker compose up` dependency order | Works after healthcheck hardening |

---

## 8. AI validation (stub)

| Check | Result |
|-------|--------|
| Provider init | stub via compose env (`APP_*_AI_PROVIDER=stub`) |
| Prompt rendering | Exercised on classify/match/optimize/analyze (stub responses) |
| Failover | Configured to stub chain |
| Production keys | Not used in this staging run |

---

## 9. Observability

| Check | Result |
|-------|--------|
| Structured console logs | ISO8601 + logger |
| Correlation IDs | Present on errors (`correlationId=…`) |
| Health indicators | liveness/readiness groups |
| Metrics (docker profile) | health,info only (prometheus not exposed on docker profile) |
| Flyway audit trail | `flyway_schema_history` |

---

## 10. Failed checks

| Item | Severity | Disposition |
|------|----------|-------------|
| Initial bind **5432 already allocated** (host Postgres) | High (local env) | **Fixed:** host port default **5433** |
| Backend never healthy — **Flyway not running** | **Blocker** | **Fixed:** `spring-boot-starter-flyway` |
| Backend race during Postgres init on bind mount | Medium | **Fixed:** stronger PG healthcheck + start_period |
| Huge frontend Docker context (node_modules) | Medium | **Fixed:** `.dockerignore` |
| Incomplete backend Docker context | Medium | **Fixed:** backend `.dockerignore` |
| Smoke POST optimize without JSON content-type → 500 | Low (client) | Documented; retest with `application/json` **PASS** |
| `/auth/me` after logout → 500 (not 401) | Low | Residual product polish — not fixed this sprint |
| OpenAPI unavailable on docker profile | By design | Use local profile / CI artifact for docs |
| pgAdmin not in compose | Gap | Optional ops tool — not required for RC |

---

## 11. Deployment fixes applied

| File | Fix |
|------|-----|
| `backend/app/pom.xml` | Add **`spring-boot-starter-flyway`** (Spring Boot 4 requires starter for autoconfig; `flyway-core` alone did not migrate) |
| `docker-compose.yml` | Postgres host port `5433`; stronger PG healthcheck; stub AI env vars; curl healthcheck (prior) |
| `backend/.dockerignore` | Exclude `target/`, build noise |
| `frontend-ng/.dockerignore` | Exclude `node_modules/`, `dist/` |
| `.env` (local staging, gitignored) | Real JWT/DB/Redis secrets for compose |

---

## 12. Remaining operational risks

1. **Dual Gen-1 / Gen-2 APIs** — client confusion risk  
2. **Document virus scan / encryption** default no-op  
3. **Stub AI** in this staging; real provider latency/cost not measured  
4. **Windows bind-mount Postgres** init can be slow / flaky; prefer named volume or Linux CI runners for prod-like staging  
5. **Host port conflicts** — document `POSTGRES_HOST_PORT`  
6. **Logout/token edge** — post-logout `/me` should be 401  
7. **No production TLS / secret manager** in this exercise  
8. **npm audit** vulnerabilities on frontend build (image still builds)

---

## 13. Evidence summary

```
Flyway: V1–V9 success (9 rows)
Backend cold start: ~59s (first migrate)
Backend restart healthy: ~40s
Memory backend: ~540 MiB idle
Gen-2 E2E steps 1–12: PASS
Gen-1 smoke-api.ps1: PASS
Restart recovery PG/Redis/backend: PASS
```

---

## 14. Stop

Staging validation complete.  

**Recommendation: RELEASE CANDIDATE READY**  
**Promote version label: v1.0.0** (after org production checklist: TLS, real AI keys if needed, backup drill, secret manager).

**STOP.**
```
