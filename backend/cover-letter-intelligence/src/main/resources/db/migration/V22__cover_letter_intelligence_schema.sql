-- Cover Letter Intelligence (cl_*) — Phase 16.5 Part 1

CREATE TABLE cl_workspaces (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    owner_user_id           UUID         NOT NULL,
    profile_id              UUID         NOT NULL,
    job_id                  UUID         NOT NULL,
    company_id              UUID,
    application_id          UUID,
    title                   VARCHAR(300) NOT NULL,
    status                  VARCHAR(32)  NOT NULL,
    tone                    VARCHAR(32)  NOT NULL,
    language                VARCHAR(16)  NOT NULL,
    target_length           VARCHAR(32),
    structure_prefs_json    TEXT,
    active_version_id       UUID,
    latest_version_number   INTEGER      NOT NULL DEFAULT 0,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cl_workspaces_tenant ON cl_workspaces (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_workspaces_owner ON cl_workspaces (tenant_id, owner_user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_workspaces_status ON cl_workspaces (tenant_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_workspaces_profile_job ON cl_workspaces (tenant_id, owner_user_id, profile_id, job_id)
    WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_workspaces_created ON cl_workspaces (tenant_id, created_at DESC) WHERE deleted_at IS NULL;

CREATE TABLE cl_versions (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cl_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    version_number          INTEGER      NOT NULL,
    body                    TEXT         NOT NULL,
    body_markdown           TEXT,
    tone                    VARCHAR(32)  NOT NULL,
    language                VARCHAR(16)  NOT NULL,
    source                  VARCHAR(64),
    alignment_score         DOUBLE PRECISION,
    generation_id           UUID,
    parent_version_id       UUID,
    generated_at            TIMESTAMP WITH TIME ZONE,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_cl_versions_workspace_number UNIQUE (workspace_id, version_number)
);

CREATE INDEX idx_cl_versions_workspace ON cl_versions (workspace_id, version_number DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_versions_tenant ON cl_versions (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_versions_created ON cl_versions (workspace_id, created_at DESC) WHERE deleted_at IS NULL;

CREATE TABLE cl_templates (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    owner_user_id           UUID,
    name                    VARCHAR(200) NOT NULL,
    template_type           VARCHAR(32)  NOT NULL,
    body_template           TEXT         NOT NULL,
    default_tone            VARCHAR(32),
    default_language        VARCHAR(16),
    is_system               BOOLEAN      NOT NULL DEFAULT FALSE,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cl_templates_tenant ON cl_templates (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_templates_owner ON cl_templates (tenant_id, owner_user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_templates_type ON cl_templates (tenant_id, template_type) WHERE deleted_at IS NULL;

CREATE TABLE cl_generations (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cl_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    status                  VARCHAR(32)  NOT NULL,
    template_id             UUID,
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    provider_id             VARCHAR(64),
    request_id              VARCHAR(64),
    tokens_used             INTEGER,
    result_version_id       UUID,
    error_message           TEXT,
    started_at              TIMESTAMP WITH TIME ZONE,
    completed_at            TIMESTAMP WITH TIME ZONE,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cl_generations_workspace ON cl_generations (workspace_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_generations_tenant ON cl_generations (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_generations_status ON cl_generations (workspace_id, status) WHERE deleted_at IS NULL;

CREATE TABLE cl_feedback (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cl_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    version_id              UUID         NOT NULL,
    owner_user_id           UUID         NOT NULL,
    rating                  INTEGER      NOT NULL,
    comment                 TEXT,
    helpful                 BOOLEAN,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cl_feedback_workspace ON cl_feedback (workspace_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_feedback_version ON cl_feedback (version_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cl_feedback_tenant ON cl_feedback (tenant_id) WHERE deleted_at IS NULL;

CREATE TABLE cl_ai_audit (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cl_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    action                  VARCHAR(64)  NOT NULL,
    provider_id             VARCHAR(64),
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    request_id              VARCHAR(64),
    tokens_used             INTEGER,
    detail                  TEXT,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_cl_ai_audit_workspace ON cl_ai_audit (workspace_id, created_at DESC);
CREATE INDEX idx_cl_ai_audit_tenant ON cl_ai_audit (tenant_id, created_at DESC);
