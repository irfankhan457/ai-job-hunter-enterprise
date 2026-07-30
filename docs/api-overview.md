# API Overview

Base path: `/api/v1`  
Auth: `Authorization: Bearer <accessToken>` (except register/login/refresh/logout and Stripe webhook)

## Live documentation

| Resource | URL |
|----------|-----|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Static export | [`docs/api/openapi.json`](api/openapi.json) (written by `OpenApiIntegrationTest` on `mvn test`) |

## Authentication

| Method | Path | Description |
|--------|------|-------------|
| POST | `/auth/register` | Create tenant + owner |
| POST | `/auth/login` | Login |
| POST | `/auth/refresh` | Rotate refresh token |
| POST | `/auth/logout` | Revoke refresh token |
| GET | `/me` | Current user |
| PATCH | `/me` | Update display name |

## Organization

| Method | Path | Description |
|--------|------|-------------|
| GET | `/org/members` | List members |
| POST | `/org/members` | Add member (admin) |
| PUT | `/org/members/{id}/roles` | Update roles (admin) |

## Profiles

| Method | Path | Description |
|--------|------|-------------|
| GET | `/profiles/me` | Get or create profile |
| PUT | `/profiles/me` | Upsert profile |
| POST | `/profiles/me/extract-skills` | AI skill extraction |

## Jobs

| Method | Path | Description |
|--------|------|-------------|
| GET | `/jobs` | Search postings |
| GET | `/jobs/{id}` | Get posting |
| POST | `/jobs` | Create manual job |
| POST | `/jobs/import` | CSV/JSON import |
| GET | `/jobs/sources` | List sources |
| POST | `/jobs/sources` | Create source |
| DELETE | `/jobs/sources/{id}` | Soft-delete source |
| POST | `/jobs/sources/{id}/sync` | Sync RSS/JSON feed |

## Matching

| Method | Path | Description |
|--------|------|-------------|
| POST | `/matches/run` | Recompute matches |
| GET | `/matches` | List matches |
| GET | `/matches/{id}` | Match detail |
| PUT | `/matches/{id}/status` | Update match status |

## Applications

| Method | Path | Description |
|--------|------|-------------|
| POST | `/applications` | Create application |
| GET | `/applications` | List applications |
| GET | `/applications/pipeline` | Stage counts |
| GET | `/applications/{id}` | Detail |
| PUT | `/applications/{id}` | Update notes/docs |
| POST | `/applications/{id}/transition` | Stage transition |
| GET | `/applications/{id}/events` | Audit trail |

## AI

| Method | Path | Description |
|--------|------|-------------|
| POST | `/ai/resume/tailor` | Tailored resume draft |
| POST | `/ai/cover-letter` | Cover letter draft |
| GET | `/ai/documents` | List documents |
| POST | `/ai/documents/{id}/accept` | Accept draft |
| POST | `/ai/documents/{id}/discard` | Discard draft |
| GET | `/ai/usage` | Token usage this month |

## Notifications & Billing

| Method | Path | Description |
|--------|------|-------------|
| GET | `/notifications` | List |
| GET | `/notifications/unread-count` | Unread count |
| POST | `/notifications/{id}/read` | Mark read |
| POST | `/notifications/read-all` | Mark all read |
| GET | `/billing/plans` | List plans |
| GET | `/billing/subscription` | Current subscription |
| POST | `/billing/subscription/change-plan` | Change plan |
| POST | `/billing/stripe/webhook` | Stripe webhook (public) |
