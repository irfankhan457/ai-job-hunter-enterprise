# Operations guide

## Runtime components

| Component | Port | Health |
|-----------|------|--------|
| API (`backend/app`) | 8080 | `/actuator/health/readiness` |
| PostgreSQL 16 | 5432 | `pg_isready` |
| Redis 7 | 6379 | `PING` (AUTH required) |
| Angular UI | 4200→80 | nginx |

## Secrets

All secrets are **environment-only** via `SecretsManager` / Spring `${ENV}` placeholders. There are **no sample secret defaults** in `application.yml`.

Required for non-test runs:

- `JWT_SECRET` (≥ 32 chars, not a placeholder)
- `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`
- `APP_CORS_ORIGINS`
- `REDIS_PASSWORD` when Redis is enabled (compose)

Generate JWT: `openssl rand -base64 48`.

`scripts/run-local.ps1` can create a local `.env` with generated secrets (gitignored).

## Profiles

| Profile | Use |
|---------|-----|
| `local` | Dev machine + Postgres/Redis |
| `docker` | Compose; OpenAPI disabled |
| `prod` | Production; OpenAPI disabled; strict secret checks |
| `test` | H2 + ephemeral JWT from test harness |

## Rate limiting

Redis fixed-window (`RedisRateLimiter`). Keys: `aijh:ratelimit:{ip}:{auth|ai}`.  
When `app.redis.enabled=false` (tests only), `AllowAllRateLimiter` permits traffic (no counters).

## Migrations

See [database.md](database.md). Flyway runs on startup; Hibernate validates.

## Interview Intelligence jobs

Scheduled maintenance (enabled when `app.interview-intelligence.jobs.enabled=true`):

| Job | Config prefix | Default |
|-----|---------------|---------|
| Mock session expiry | `mock-expiry-hours`, `mock-expiry-delay-ms` | 48h idle, every 30m |
| Readiness refresh | `readiness-active-days`, `readiness-refresh-delay-ms` | 14d window, every 2h |
| Learning plan refresh | `learning-stale-hours`, `learning-refresh-delay-ms` | 72h stale, every 6h |

Test profile disables jobs (`jobs.enabled: false`). On multi-instance deploy, add leader election later to avoid duplicate work.

Metrics: in-process counters via `InterviewIntelligenceMetrics` (see [interview-intelligence.md](interview-intelligence.md)).

## Logs

Console pattern includes `correlationId`. Propagate `X-Correlation-Id` from the edge when possible.

## Backups (minimum)

1. Nightly `pg_dump` of Postgres to encrypted object storage.  
2. Redis is cache/rate-limit only — no durable business data required.  
3. Test restore quarterly (see [disaster-recovery.md](disaster-recovery.md)).
