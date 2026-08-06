-- Recruiter Intelligence (ri_*) — Phase 16.2

CREATE TABLE ri_recruiters (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    owner_user_id           UUID         NOT NULL,
    full_name               VARCHAR(300) NOT NULL,
    email                   VARCHAR(320),
    email_norm              VARCHAR(320),
    phone                   VARCHAR(64),
    linkedin_url            VARCHAR(1000),
    title                   VARCHAR(300),
    company_id              UUID,
    company_name_snapshot   VARCHAR(300),
    status                  VARCHAR(32)  NOT NULL,
    priority                VARCHAR(32)  NOT NULL,
    tags_json               TEXT,
    relationship_score      DOUBLE PRECISION NOT NULL DEFAULT 0,
    rating                  INTEGER,
    last_contacted_at       TIMESTAMP WITH TIME ZONE,
    next_follow_up_at       TIMESTAMP WITH TIME ZONE,
    notes_summary           TEXT,
    ai_summary              TEXT,
    communication_insights  TEXT,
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

CREATE INDEX idx_ri_recruiters_tenant ON ri_recruiters (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_ri_recruiters_owner ON ri_recruiters (tenant_id, owner_user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_ri_recruiters_email ON ri_recruiters (tenant_id, email_norm) WHERE deleted_at IS NULL AND email_norm IS NOT NULL;
CREATE INDEX idx_ri_recruiters_company ON ri_recruiters (tenant_id, company_id) WHERE deleted_at IS NULL AND company_id IS NOT NULL;
CREATE INDEX idx_ri_recruiters_follow_up ON ri_recruiters (tenant_id, owner_user_id, next_follow_up_at)
    WHERE deleted_at IS NULL AND next_follow_up_at IS NOT NULL;
CREATE INDEX idx_ri_recruiters_status ON ri_recruiters (tenant_id, status) WHERE deleted_at IS NULL;

CREATE TABLE ri_notes (
    id              UUID PRIMARY KEY,
    recruiter_id    UUID         NOT NULL REFERENCES ri_recruiters (id) ON DELETE CASCADE,
    tenant_id       UUID         NOT NULL,
    author_user_id  UUID         NOT NULL,
    body            TEXT         NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at      TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_ri_notes_recruiter ON ri_notes (recruiter_id, created_at DESC) WHERE deleted_at IS NULL;

CREATE TABLE ri_communications (
    id              UUID PRIMARY KEY,
    recruiter_id    UUID         NOT NULL REFERENCES ri_recruiters (id) ON DELETE CASCADE,
    tenant_id       UUID         NOT NULL,
    author_user_id  UUID         NOT NULL,
    channel         VARCHAR(32)  NOT NULL,
    direction       VARCHAR(16)  NOT NULL,
    subject         VARCHAR(500),
    body            TEXT,
    occurred_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    application_id  UUID,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at      TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_ri_comms_recruiter ON ri_communications (recruiter_id, occurred_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_ri_comms_tenant ON ri_communications (tenant_id, occurred_at DESC) WHERE deleted_at IS NULL;

CREATE TABLE ri_follow_ups (
    id              UUID PRIMARY KEY,
    recruiter_id    UUID         NOT NULL REFERENCES ri_recruiters (id) ON DELETE CASCADE,
    tenant_id       UUID         NOT NULL,
    owner_user_id   UUID         NOT NULL,
    due_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    reminder_at     TIMESTAMP WITH TIME ZONE,
    message         TEXT,
    status          VARCHAR(32)  NOT NULL,
    completed_at    TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at      TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_ri_follow_ups_owner ON ri_follow_ups (tenant_id, owner_user_id, due_at)
    WHERE deleted_at IS NULL AND status = 'OPEN';
CREATE INDEX idx_ri_follow_ups_recruiter ON ri_follow_ups (recruiter_id, due_at) WHERE deleted_at IS NULL;

CREATE TABLE ri_favorites (
    id              UUID PRIMARY KEY,
    tenant_id       UUID         NOT NULL,
    owner_user_id   UUID         NOT NULL,
    recruiter_id    UUID         NOT NULL REFERENCES ri_recruiters (id) ON DELETE CASCADE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_ri_favorites UNIQUE (tenant_id, owner_user_id, recruiter_id)
);
CREATE INDEX idx_ri_favorites_owner ON ri_favorites (tenant_id, owner_user_id);

CREATE TABLE ri_application_links (
    id              UUID PRIMARY KEY,
    tenant_id       UUID         NOT NULL,
    recruiter_id    UUID         NOT NULL REFERENCES ri_recruiters (id) ON DELETE CASCADE,
    application_id  UUID         NOT NULL,
    created_by      UUID         NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_ri_app_link UNIQUE (tenant_id, recruiter_id, application_id)
);
CREATE INDEX idx_ri_app_links_recruiter ON ri_application_links (recruiter_id);
CREATE INDEX idx_ri_app_links_app ON ri_application_links (tenant_id, application_id);

CREATE TABLE ri_ai_audit (
    id              UUID PRIMARY KEY,
    recruiter_id    UUID         NOT NULL REFERENCES ri_recruiters (id) ON DELETE CASCADE,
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
CREATE INDEX idx_ri_ai_audit_recruiter ON ri_ai_audit (recruiter_id, created_at DESC);
