# Deployment guide

## Prerequisites

- JDK 24+ / container images based on Temurin 24  
- PostgreSQL 16  
- Redis 7 with password  
- Secrets injected via orchestrator (never bake into images)

## Docker Compose

```bash
cp .env.example .env
# fill JWT_SECRET, DATABASE_PASSWORD, POSTGRES_PASSWORD, REDIS_PASSWORD, APP_CORS_ORIGINS
docker compose up --build
```

Compose uses `${VAR:?set VAR}` so missing secrets fail fast.

## Kubernetes

Manifests: `deploy/k8s/`  
Helm chart: `deploy/helm/ai-job-hunter/`

1. Create namespace.  
2. Create Secret with `JWT_SECRET`, `DATABASE_PASSWORD`, `REDIS_PASSWORD`, `XAI_API_KEY`.  
3. Apply ConfigMap for non-secret config.  
4. Deploy backend Deployment/Service + frontend.  
5. Configure probes: readiness `/actuator/health/readiness`, liveness `/actuator/health/liveness`.

## Hardening checklist

- [ ] `SPRING_PROFILES_ACTIVE=prod`  
- [ ] TLS at ingress  
- [ ] NetworkPolicy: only frontend/API and API/DB/Redis  
- [ ] Swagger/metrics not public (secured or disabled)  
- [ ] Image scanned (Trivy) before promote  

## Rollback

1. Redeploy previous image tag.  
2. Do **not** reverse Flyway automatically — prepare down migrations only if designed.  
3. Restore DB from backup if schema migration was destructive (prefer additive migrations).
