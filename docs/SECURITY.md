# Security policy

## Reporting

Report vulnerabilities privately to the maintainers (do not open public issues with exploit detail).

## Secrets

Secrets are resolved only through environment / `SecretsManager`. **No secret values are defaulted in application config.**

| Secret | Env var | Rule |
|--------|---------|------|
| JWT signing key | `JWT_SECRET` | ≥ 32 random chars; no placeholders |
| Database password | `DATABASE_PASSWORD` | Strong unique password |
| Redis password | `REDIS_PASSWORD` | Required when Redis enabled |
| xAI API key | `XAI_API_KEY` | Restrict by environment |
| Stripe webhook | `STRIPE_WEBHOOK_SECRET` | Required when Stripe enabled |

`ProductionSecurityGuard` fails startup if JWT/DB secrets are missing or look like placeholders.

## Endpoint security

| Path | Access |
|------|--------|
| `/actuator/health/**` (probes) | Public |
| `/v3/api-docs/**`, `/swagger-ui/**` | Authenticated JWT |
| `/actuator/prometheus`, `/actuator/metrics/**` | Admin roles |
| Auth register/login/refresh/logout | Public + rate limited (Redis) |
| All other API | Authenticated |

## Headers

CSP, HSTS, `X-Content-Type-Options`, `X-Frame-Options: DENY`, Referrer-Policy, Permissions-Policy.

## Authentication

- Access tokens: short-lived JWT (HMAC).  
- Refresh tokens: opaque, **SHA-256 hashed** at rest; rotatable; revocable on logout.  
- Passwords: BCrypt.  
- Multi-tenancy: JWT `tid` claim scopes data access.

## Production hardening checklist

- [ ] Override all secrets via env/secret manager  
- [ ] Disable public Swagger/metrics (default for `docker`/`prod` profiles)  
- [ ] Network-restrict `/actuator/**` except health/readiness for probes  
- [ ] Redis AUTH if Redis is shared  
- [ ] TLS termination at edge  
- [ ] CORS origins limited to real SPA hosts  
- [ ] Dependency scanning in CI (recommended: Trivy / Dependabot)

## Rate limiting

`RateLimitFilter` applies per-IP limits (via `RateLimiterPort` — Redis when enabled) to:

- `/api/v1/auth/**` (`app.rate-limit.auth-per-minute`)
- AI-heavy paths (`app.rate-limit.ai-per-minute`):
  - `/api/v1/ai/**`
  - `/api/v1/job-intelligence/**`
  - `/api/v1/candidate-intelligence/**`
  - `/api/v1/resume-optimizer/**`
  - `/api/v1/resume-parser/**`

## File upload

- Multipart cap: 25MB (`spring.servlet.multipart` + Document Platform check)
- Allowed types: PDF, DOCX, TXT with magic-byte validation
- Filenames sanitized for storage keys and `Content-Disposition`
- Local blob keys cannot escape storage root

## Prompt injection (defense in depth)

- Template variables sanitized (`PromptSafety`) before LLM substitution
- System prompts instruct models to ignore instructions inside user/document data
- Max tokens and top-K AI usage bounds reduce blast radius
