# AI Job Hunter Enterprise

Production multi-tenant SaaS for AI-assisted job hunting: organizations register candidates, maintain profiles, ingest jobs, score matches, track applications, generate tailored documents with Spring AI (xAI/Grok), and manage subscription plans.

This repository is a **complete foundation** — modular backend, Angular UI, Docker, JWT auth, Flyway, OpenAPI, health checks, CI, and operator scripts.

---

## Foundation checklist

| # | Requirement | Location / status |
|---|-------------|-------------------|
| 1 | Multi-module Maven project | `backend/pom.xml` + 10 modules |
| 2 | Java 24 | `maven.compiler.release=24` |
| 3 | Spring Boot 4 | Parent `4.1.0` |
| 4 | Angular 20 frontend | `frontend-ng/` (Material) |
| 5 | PostgreSQL | Compose + Flyway + `DATABASE_*` env |
| 6 | Docker | `docker-compose.yml`, module Dockerfiles |
| 7 | JWT authentication | `identity` + `SecurityConfig` |
| 8 | User registration | `POST /api/v1/auth/register` |
| 9 | Login | `POST /api/v1/auth/login` |
| 10 | Refresh token | `POST /api/v1/auth/refresh` (hashed at rest) |
| 11 | Role-based security | `@PreAuthorize` + roles on principal |
| 12 | Global exception handling | `GlobalExceptionHandler` (problem-style JSON) |
| 13 | Validation | Jakarta Validation on request DTOs |
| 14 | Swagger / OpenAPI | springdoc + `docs/api/openapi.json` |
| 15 | Flyway migrations | `backend/app/src/main/resources/db/migration` |
| 16 | Logging | Structured console pattern + `correlationId` MDC |
| 17 | Health check | `/actuator/health` (liveness/readiness probes) |
| 18 | Build scripts | `scripts/build.*`, `test.*`, `run-local.*`, `smoke-api.*` |
| 19 | README | This file |
| 20 | Production folder structure | [docs/folder-structure.md](docs/folder-structure.md) |

Architecture deep-dive: [docs/architecture.md](docs/architecture.md).  
Agent runtime: [docs/agent-runtime.md](docs/agent-runtime.md) · Orchestrator: [docs/agent-orchestrator.md](docs/agent-orchestrator.md).  
Architecture audit (score **9.6/10**): [docs/architecture-audit-report.md](docs/architecture-audit-report.md).  
Security: [docs/SECURITY.md](docs/SECURITY.md) · Operations: [docs/OPERATIONS.md](docs/OPERATIONS.md) · Database: [docs/database.md](docs/database.md).

---

## Stack

| Layer | Technology |
|-------|------------|
| Language | **Java 24** |
| Backend | **Spring Boot 4.1**, **Maven** multi-module modular monolith |
| Security | **Spring Security** + **JWT** (access + hashed refresh) |
| Data | **PostgreSQL 16**, **Flyway**, Redis (optional) |
| AI | **Spring AI 2** (OpenAI-compatible client → xAI / Grok) |
| Frontend | **Angular 20** + **Angular Material** (`frontend-ng/`) |
| API docs | springdoc OpenAPI 3 |
| Deploy | Docker Compose, Kubernetes, Helm |

---

## Repository layout

```
backend/          Maven modular monolith (common … app)
frontend-ng/      Angular 20 primary UI
docs/             Architecture, API, folder structure
scripts/          Build, test, run-local, smoke
deploy/           k8s + Helm
docker-compose.yml
.env.example
```

Full tree: [docs/folder-structure.md](docs/folder-structure.md).

### Backend modules

| Module | Purpose |
|--------|---------|
| `common` | Tenancy, DDD, shared ports, errors, security principal |
| `identity` | Tenants, users, JWT register/login/refresh/logout, org members |
| `profile` | Candidate profile, skills, experience, education |
| `jobs` | Job postings, sources, CSV/JSON/RSS ingestion |
| `matching` | Deterministic match scoring |
| `applications` | Application tracker + stage domain events |
| `ai` | Document generation + token metering |
| `notifications` | In-app notifications |
| `billing` | Plans, subscription, Stripe HMAC webhook |
| `app` | Composition root: Security, OpenAPI, Flyway, actuators |

---

## Prerequisites

- **JDK 24+** (JDK 25 works with `--release 24`)
- **Maven 3.9+** (or `.tools/apache-maven-3.9.9` on this machine)
- **Node.js 20+** and npm
- **Docker** (Postgres + Redis; full stack optional)

---

## Configuration

```bash
cp .env.example .env
```

| Variable | Purpose |
|----------|---------|
| `DATABASE_URL` / `USER` / `PASSWORD` | PostgreSQL JDBC |
| `REDIS_HOST` / `REDIS_PORT` | Redis |
| `JWT_SECRET` | **≥ 32 chars**; use a long random secret in production |
| `JWT_ACCESS_TOKEN_MINUTES` | Access token TTL (default 15) |
| `JWT_REFRESH_TOKEN_DAYS` | Refresh TTL (default 14) |
| `XAI_API_KEY` / `XAI_BASE_URL` / `XAI_MODEL` | Spring AI → xAI |
| `AI_ENABLED` / `AI_MONTHLY_TOKEN_LIMIT` | AI feature flags |
| `APP_CORS_ORIGINS` | Browser origins for SPA |
| `BILLING_STRIPE_ENABLED` / `STRIPE_WEBHOOK_SECRET` | Billing webhook |
| `MAIL_ENABLED` / SMTP_* | Optional email |

Never commit real secrets. `.env` is gitignored.

---

## Quick start (local)

### 1. Infrastructure

```bash
cp .env.example .env
docker compose up -d postgres redis
```

### 2. Backend

```bash
cd backend
mvn spring-boot:run -pl app
```

Windows helper (starts Postgres/Redis then the app):

```powershell
.\scripts\run-local.ps1
```

Unix:

```bash
chmod +x scripts/*.sh
./scripts/run-local.sh
```

| Endpoint | URL |
|----------|-----|
| API | http://localhost:8080 |
| Health | http://localhost:8080/actuator/health |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

### 3. Frontend (Angular 20)

```bash
cd frontend-ng
npm install
npm start
```

UI: http://localhost:4200 (proxies `/api` → `http://localhost:8080`).

### Full stack Docker

```bash
cp .env.example .env
# set XAI_API_KEY for live AI
docker compose up --build
```

---

## Authentication API

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/auth/register` | Public | Create tenant + owner; returns tokens |
| POST | `/api/v1/auth/login` | Public | Email/password → tokens |
| POST | `/api/v1/auth/refresh` | Public | Rotate refresh; new access |
| POST | `/api/v1/auth/logout` | Public | Revoke refresh token |
| GET | `/api/v1/me` | Bearer | Current user |
| PATCH | `/api/v1/me` | Bearer | Update display name |

Send `Authorization: Bearer <accessToken>` on secured routes. Roles include `ORG_OWNER`, `ORG_ADMIN`, `MEMBER`, `CANDIDATE`, and others; controllers use `@PreAuthorize`.

Register example:

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{
    "organizationName":"Acme",
    "organizationSlug":"acme",
    "fullName":"Ada Lovelace",
    "email":"ada@acme.test",
    "password":"SecurePass1!"
  }'
```

---

## Database (Flyway)

- Scripts: `backend/app/src/main/resources/db/migration/`
- Baseline: `V1__init_schema.sql` (all domain tables + plan seed)
- Prod/local: Flyway **enabled**, Hibernate `ddl-auto: **validate**`
- Tests: H2 `create-drop`, Flyway **off**

On app start against Postgres, Flyway migrates then Hibernate validates the schema.

---

## Observability

| Feature | Detail |
|---------|--------|
| Logging | ISO-8601 console pattern with `correlationId=%X{correlationId}` |
| Health | `/actuator/health` (+ Kubernetes probes) |
| Info | `/actuator/info` |
| Metrics | `/actuator/metrics`, `/actuator/prometheus` (when enabled) |

---

## Build & test scripts

| Script | Purpose |
|--------|---------|
| `scripts/build.sh` / `build.ps1` | `mvn package` + Angular production build |
| `scripts/test.sh` / `test.ps1` | Full backend `mvn test` |
| `scripts/run-local.sh` / `run-local.ps1` | Compose DB + `spring-boot:run` |
| `scripts/smoke-api.sh` / `smoke-api.ps1` | Register → profile → job → match → application |

```bash
# Linux/macOS
./scripts/test.sh
./scripts/build.sh

# Windows PowerShell
.\scripts\test.ps1
.\scripts\build.ps1
```

Manual Maven:

```bash
cd backend
mvn test
mvn -DskipTests package
```

---

## API documentation

| Resource | Location |
|----------|----------|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Live OpenAPI | http://localhost:8080/v3/api-docs |
| Static export | [docs/api/openapi.json](docs/api/openapi.json) |
| Human overview | [docs/api-overview.md](docs/api-overview.md) |

---

## Spring AI / xAI

```yaml
spring:
  ai:
    openai:
      api-key: ${XAI_API_KEY}
      base-url: ${XAI_BASE_URL:https://api.x.ai}
      chat:
        options:
          model: ${XAI_MODEL:grok-4.5}
```

xAI is OpenAI-compatible; Spring AI routes chat through this base URL. Integration tests use a mock LLM provider and do not call the network.

---

## Security notes

- Generate production `JWT_SECRET` with at least 32 random bytes (e.g. `openssl rand -base64 48`).
- Refresh tokens are **hashed** before storage; logout revokes them.
- Multi-tenancy: JWT `tid` claim scopes every tenant-owned query.
- Stripe webhook verifies **HMAC** when billing is enabled.
- Do not expose actuator details publicly without authentication in production.

---

## CI

GitHub Actions (`.github/workflows/ci.yml`):

1. **Backend** — Temurin **Java 24**, `mvn test`, `mvn package`
2. **Frontend** — Node 20, `npm ci`, `npm run build` in `frontend-ng`

---

## Deploy

- **Compose:** `docker compose up --build`
- **Kubernetes:** `deploy/k8s/`
- **Helm:** `deploy/helm/ai-job-hunter/`

Use secrets for `JWT_SECRET`, database passwords, and `XAI_API_KEY`.

---

## Further reading

| Doc | Content |
|-----|---------|
| [docs/architecture.md](docs/architecture.md) | Hexagonal + DDD, modules, events, tenancy |
| [docs/folder-structure.md](docs/folder-structure.md) | Production tree |
| [docs/api-overview.md](docs/api-overview.md) | REST surface summary |
| [docs/api/openapi.json](docs/api/openapi.json) | Machine-readable API |

---

## License

Proprietary — commercial SaaS product foundation.
