# Production folder structure

```
JobFinderGrokAgent/
├── .github/
│   └── workflows/
│       └── ci.yml                 # Maven (Java 24) + Angular 20 CI
├── backend/                       # Multi-module Maven modular monolith
│   ├── pom.xml                    # Parent: Java 24, Spring Boot 4.1, Spring AI BOM
│   ├── Dockerfile                 # Multi-stage Maven → Temurin 24 JRE
│   ├── common/                    # Tenancy, DDD, ports, security principal, errors
│   ├── identity/                  # JWT auth, tenants, users, org members
│   ├── profile/                   # Candidate profiles
│   ├── jobs/                      # Job postings + ingestion
│   ├── matching/                  # Scoring (hexagonal)
│   ├── applications/              # Application tracker (DDD aggregate + events)
│   ├── ai/                        # Spring AI / xAI gateway
│   ├── notifications/             # In-app notifications
│   ├── billing/                   # Plans + Stripe webhook
│   └── app/                       # Runnable Spring Boot app
│       └── src/main/
│           ├── java/.../config/   # Security, OpenAPI, mail, CORS
│           └── resources/
│               ├── application.yml
│               └── db/migration/  # Flyway SQL (PostgreSQL)
├── frontend-ng/                   # Primary UI — Angular 20 + Material
│   ├── package.json
│   ├── proxy.conf.json            # Dev proxy /api → :8080
│   ├── Dockerfile
│   └── src/app/
│       ├── core/                  # Auth service, guard, API client
│       ├── layout/
│       └── pages/                 # Login, register, dashboard, jobs, ...
├── frontend/                      # Legacy Vite UI (not primary)
├── deploy/
│   ├── k8s/                       # Namespace, deployments, configmap, secrets example
│   └── helm/ai-job-hunter/        # Helm chart
├── docs/
│   ├── architecture.md            # Hexagonal + DDD + module map
│   ├── folder-structure.md        # This file
│   ├── api-overview.md
│   └── api/openapi.json           # Static OpenAPI export
├── scripts/
│   ├── build.sh / build.ps1
│   ├── test.sh / test.ps1
│   ├── run-local.sh / run-local.ps1
│   ├── smoke-api.sh / smoke-api.ps1
├── docker-compose.yml             # Postgres, Redis, backend, frontend
├── .env.example
├── .gitignore
└── README.md
```

## Module dependency direction

```
app
 └─ identity, profile, jobs, matching, applications, ai, notifications, billing
      └─ common
```

Feature modules must not import each other’s domain packages for reads; they use **ports** in `common.port`.

## Runtime entry points

| What | How |
|------|-----|
| API process | `backend/app` Spring Boot main (`AiJobHunterApplication`) |
| Schema | Flyway under `backend/app/src/main/resources/db/migration` |
| UI (dev) | `frontend-ng` `ng serve` + proxy |
| UI (prod image) | `frontend-ng` nginx static + reverse proxy to API |
