# Monitoring guide

## Health endpoints

| Path | Auth | Purpose |
|------|------|---------|
| `/actuator/health/liveness` | Public | Process alive |
| `/actuator/health/readiness` | Public | Accept traffic |
| `/actuator/health` | Public (summary) | Aggregate status |
| `/actuator/prometheus` | **Admin JWT** | Metrics scrape |
| `/actuator/metrics/**` | **Admin JWT** | Micrometer |

## Recommended scrapes

- Prometheus scrapes `/actuator/prometheus` with a service account JWT or sidecar network policy + authenticated proxy.  
- Never expose Prometheus publicly without auth (enforced in `SecurityConfig`).

## Key metrics

- HTTP latency/error rate by endpoint  
- Hikari pool active/pending  
- JVM memory / GC  
- Custom AI usage (DB + business metrics)  
- Redis rate-limit errors (connection failures)

## Alerts (starter)

| Alert | Condition |
|-------|-----------|
| API down | readiness fail ≥ 2m |
| Error rate | 5xx > 2% for 5m |
| DB pool exhaustion | pending > 0 for 5m |
| Disk | Postgres volume > 85% |

## Correlation

Logs include `correlationId` (MDC). Edge should set `X-Correlation-Id` when present.
