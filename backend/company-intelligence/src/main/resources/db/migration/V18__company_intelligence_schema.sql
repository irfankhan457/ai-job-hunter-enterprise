-- Company Intelligence (co_*) — Phase 16.1

CREATE TABLE co_companies (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    owner_user_id           UUID         NOT NULL,
    name                    VARCHAR(300) NOT NULL,
    domain                  VARCHAR(300),
    industry                VARCHAR(120),
    company_size            VARCHAR(32),
    headquarters            VARCHAR(300),
    office_locations_json   TEXT,
    technology_stack_json   TEXT,
    hiring_trends_json      TEXT,
    hiring_status           VARCHAR(32),
    salary_min              INTEGER,
    salary_max              INTEGER,
    salary_currency         VARCHAR(8),
    benefits_json           TEXT,
    work_model              VARCHAR(32),
    visa_sponsorship        BOOLEAN      NOT NULL DEFAULT FALSE,
    interview_difficulty    VARCHAR(32),
    interview_process_json  TEXT,
    culture_notes           TEXT,
    culture_themes_json     TEXT,
    website_url             VARCHAR(1000),
    description             TEXT,
    user_notes_summary      TEXT,
    ai_summary              TEXT,
    ai_risk_assessment      TEXT,
    ai_hiring_insights      TEXT,
    ai_confidence           DOUBLE PRECISION,
    ai_provider             VARCHAR(64),
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    ai_generated_at         TIMESTAMP WITH TIME ZONE,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_co_companies_tenant ON co_companies (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_co_companies_owner ON co_companies (tenant_id, owner_user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_co_companies_name ON co_companies (tenant_id, lower(name)) WHERE deleted_at IS NULL;
CREATE INDEX idx_co_companies_domain ON co_companies (tenant_id, lower(domain)) WHERE deleted_at IS NULL AND domain IS NOT NULL;
CREATE INDEX idx_co_companies_industry ON co_companies (tenant_id, industry) WHERE deleted_at IS NULL;

CREATE TABLE co_company_notes (
    id              UUID PRIMARY KEY,
    company_id      UUID         NOT NULL REFERENCES co_companies (id) ON DELETE CASCADE,
    tenant_id       UUID         NOT NULL,
    author_user_id  UUID         NOT NULL,
    body            TEXT         NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at      TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_co_notes_company ON co_company_notes (company_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_co_notes_tenant ON co_company_notes (tenant_id) WHERE deleted_at IS NULL;

CREATE TABLE co_watchlist (
    id              UUID PRIMARY KEY,
    tenant_id       UUID         NOT NULL,
    owner_user_id   UUID         NOT NULL,
    company_id      UUID         NOT NULL REFERENCES co_companies (id) ON DELETE CASCADE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_co_watchlist_user_company UNIQUE (tenant_id, owner_user_id, company_id)
);

CREATE INDEX idx_co_watchlist_owner ON co_watchlist (tenant_id, owner_user_id);

CREATE TABLE co_job_links (
    id              UUID PRIMARY KEY,
    tenant_id       UUID         NOT NULL,
    company_id      UUID         NOT NULL REFERENCES co_companies (id) ON DELETE CASCADE,
    job_id          UUID         NOT NULL,
    created_by      UUID         NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_co_job_link UNIQUE (tenant_id, company_id, job_id)
);

CREATE INDEX idx_co_job_links_company ON co_job_links (company_id);
CREATE INDEX idx_co_job_links_job ON co_job_links (tenant_id, job_id);

CREATE TABLE co_application_links (
    id              UUID PRIMARY KEY,
    tenant_id       UUID         NOT NULL,
    company_id      UUID         NOT NULL REFERENCES co_companies (id) ON DELETE CASCADE,
    application_id  UUID         NOT NULL,
    created_by      UUID         NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_co_app_link UNIQUE (tenant_id, company_id, application_id)
);

CREATE INDEX idx_co_app_links_company ON co_application_links (company_id);
CREATE INDEX idx_co_app_links_app ON co_application_links (tenant_id, application_id);

CREATE TABLE co_ai_audit (
    id              UUID PRIMARY KEY,
    company_id      UUID         NOT NULL REFERENCES co_companies (id) ON DELETE CASCADE,
    tenant_id       UUID         NOT NULL,
    action          VARCHAR(64)  NOT NULL,
    provider_id     VARCHAR(64),
    prompt_name     VARCHAR(120),
    prompt_version  VARCHAR(32),
    request_id      VARCHAR(64),
    tokens_used     INTEGER,
    detail          TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_co_ai_audit_company ON co_ai_audit (company_id, created_at DESC);
