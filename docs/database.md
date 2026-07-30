# Database & Flyway operations

## Ownership model

| Environment | Schema owner | Hibernate |
|-------------|--------------|-----------|
| local / docker / prod | **Flyway** (`classpath:db/migration`) | `ddl-auto: validate` |
| unit/IT (`test` profile) | Hibernate | `create-drop` on H2; Flyway **disabled** |

## Location

```
backend/app/src/main/resources/db/migration/
  V1__init_schema.sql              # Gen-1 baseline tables + plan seed
  V9__performance_indexes.sql      # additive hot-path indexes (safe)

# Gen-2 BC schemas (also on classpath via module JARs):
#   V2 profile-intelligence … V8 application-management
```

Naming: `V{version}__{description}.sql` (Flyway versioned migrations).

See also: [database-report.md](./database-report.md), [performance-report.md](./performance-report.md), [optimizations-applied.md](./optimizations-applied.md).

## Rules

1. **Never edit** a migration that has already been applied in a shared environment.  
2. Always add a **new version** (`V2__…`, `V3__…`).  
3. Keep migrations **forward-only** and PostgreSQL-compatible.  
4. After change, run app against Postgres and confirm Hibernate validate succeeds.  
5. Prefer additive changes (new columns nullable or with defaults; new indexes).

## Apply

Flyway runs automatically on Spring Boot startup when `spring.flyway.enabled=true` (default for non-test).

```bash
docker compose up -d postgres
cd backend
mvn -pl app spring-boot:run
```

## Local reset

```bash
docker compose down
# remove volume data
rm -rf .data/postgres   # Unix
# or delete .data\postgres on Windows
docker compose up -d postgres
```

## Entity alignment

`V1__init_schema.sql` matches current JPA `@Entity` tables:

- identity: tenants, users, user_roles, refresh_tokens  
- profile: candidate_profiles, profile_skills, work_experiences, educations  
- jobs: job_sources, job_postings  
- matching: job_matches  
- applications: applications, application_events  
- ai: generated_documents, ai_usage_events  
- notifications: notifications  
- billing: subscription_plans, tenant_subscriptions  

## Multi-tenancy

Shared schema; tenant-owned rows include `tenant_id`. Queries must always scope by authenticated tenant.

## Soft deletes

Many aggregates have `deleted_at`. Repository methods should filter `deleted_at is null`.
