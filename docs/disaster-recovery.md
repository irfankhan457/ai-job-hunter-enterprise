# Disaster recovery

## RTO / RPO targets (suggested)

| Tier | RPO | RTO |
|------|-----|-----|
| Standard SaaS | ≤ 24h | ≤ 4h |
| Critical | ≤ 1h | ≤ 1h |

Adjust to commercial SLAs.

## Failure modes

| Scenario | Response |
|----------|----------|
| API pod crash | K8s restart; stateless JWT |
| Postgres loss | Restore latest dump; re-point `DATABASE_URL` |
| Redis loss | Rate limits fail open/closed based on config; business data unaffected |
| Region outage | Fail over to secondary region replica + traffic shift |
| Secret leak | Rotate `JWT_SECRET` (forces re-login), DB password, API keys |

## Backup

- **Postgres:** automated daily dump + WAL archiving if RPO < 24h.  
- **Secrets:** managed in secret store with versioning.  
- **Artifacts:** immutable image tags in registry.

## Restore drill (quarterly)

1. Provision empty Postgres.  
2. Restore dump.  
3. Run app with Flyway (should be no-op if dump is post-migrate).  
4. Smoke: register → profile → job → application (`scripts/smoke-api.*`).  
5. Document duration and gaps.
