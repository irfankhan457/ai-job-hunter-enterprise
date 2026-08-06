-- AI Career Coach (cc_*) — Phase 16.4 Part 1

CREATE TABLE cc_workspaces (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    owner_user_id           UUID         NOT NULL,
    profile_id              UUID,
    title                   VARCHAR(300) NOT NULL,
    status                  VARCHAR(32)  NOT NULL,
    horizon                 VARCHAR(32),
    target_roles_json       TEXT,
    preferences_json        TEXT,
    insights_json           TEXT,
    overall_progress_pct    DOUBLE PRECISION NOT NULL DEFAULT 0,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cc_workspaces_tenant ON cc_workspaces (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_workspaces_owner ON cc_workspaces (tenant_id, owner_user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_workspaces_profile ON cc_workspaces (tenant_id, profile_id) WHERE deleted_at IS NULL AND profile_id IS NOT NULL;
CREATE INDEX idx_cc_workspaces_status ON cc_workspaces (tenant_id, status) WHERE deleted_at IS NULL;

CREATE TABLE cc_goals (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cc_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    title                   VARCHAR(300) NOT NULL,
    description             TEXT,
    target_role             VARCHAR(200),
    target_date             DATE,
    priority                VARCHAR(32)  NOT NULL,
    status                  VARCHAR(32)  NOT NULL,
    success_criteria_json   TEXT,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cc_goals_workspace ON cc_goals (workspace_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_goals_tenant ON cc_goals (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_goals_status ON cc_goals (workspace_id, status) WHERE deleted_at IS NULL;

CREATE TABLE cc_roadmaps (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cc_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    title                   VARCHAR(300) NOT NULL,
    summary                 TEXT,
    status                  VARCHAR(32)  NOT NULL,
    version_number          INTEGER      NOT NULL DEFAULT 1,
    generated_at            TIMESTAMP WITH TIME ZONE,
    ai_provider             VARCHAR(64),
    prompt_name             VARCHAR(120),
    prompt_version          VARCHAR(32),
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cc_roadmaps_workspace ON cc_roadmaps (workspace_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_roadmaps_tenant ON cc_roadmaps (tenant_id) WHERE deleted_at IS NULL;

CREATE TABLE cc_milestones (
    id                      UUID PRIMARY KEY,
    roadmap_id              UUID         NOT NULL REFERENCES cc_roadmaps (id) ON DELETE CASCADE,
    workspace_id            UUID         NOT NULL,
    tenant_id               UUID         NOT NULL,
    title                   VARCHAR(300) NOT NULL,
    description             TEXT,
    ordinal                 INTEGER      NOT NULL DEFAULT 0,
    status                  VARCHAR(32)  NOT NULL,
    target_date             DATE,
    completed_at            TIMESTAMP WITH TIME ZONE,
    est_hours               INTEGER,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cc_milestones_roadmap ON cc_milestones (roadmap_id, ordinal) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_milestones_workspace ON cc_milestones (workspace_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_milestones_status ON cc_milestones (workspace_id, status) WHERE deleted_at IS NULL;

CREATE TABLE cc_recommendations (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cc_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    category                VARCHAR(64)  NOT NULL,
    title                   VARCHAR(300) NOT NULL,
    body                    TEXT,
    priority                VARCHAR(32)  NOT NULL,
    status                  VARCHAR(32)  NOT NULL,
    deep_link               VARCHAR(500),
    source                  VARCHAR(64),
    confidence              DOUBLE PRECISION,
    generated_at            TIMESTAMP WITH TIME ZONE,
    dismissed_at            TIMESTAMP WITH TIME ZONE,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cc_recs_workspace ON cc_recommendations (workspace_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_recs_status ON cc_recommendations (workspace_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_recs_tenant ON cc_recommendations (tenant_id) WHERE deleted_at IS NULL;

CREATE TABLE cc_action_items (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cc_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    milestone_id            UUID,
    recommendation_id       UUID,
    title                   VARCHAR(300) NOT NULL,
    description             TEXT,
    status                  VARCHAR(32)  NOT NULL,
    due_at                  TIMESTAMP WITH TIME ZONE,
    completed_at            TIMESTAMP WITH TIME ZONE,
    ordinal                 INTEGER      NOT NULL DEFAULT 0,
    row_version             BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_cc_actions_workspace ON cc_action_items (workspace_id, ordinal) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_actions_status ON cc_action_items (workspace_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_actions_milestone ON cc_action_items (milestone_id) WHERE deleted_at IS NULL AND milestone_id IS NOT NULL;

CREATE TABLE cc_progress (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cc_workspaces (id) ON DELETE CASCADE,
    tenant_id               UUID         NOT NULL,
    metric_key              VARCHAR(120) NOT NULL,
    metric_value            DOUBLE PRECISION NOT NULL,
    unit                    VARCHAR(32),
    notes                   TEXT,
    recorded_at             TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_cc_progress_workspace_key_time UNIQUE (workspace_id, metric_key, recorded_at)
);

CREATE INDEX idx_cc_progress_workspace ON cc_progress (workspace_id, recorded_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_cc_progress_tenant ON cc_progress (tenant_id) WHERE deleted_at IS NULL;

CREATE TABLE cc_ai_audit (
    id                      UUID PRIMARY KEY,
    workspace_id            UUID         NOT NULL REFERENCES cc_workspaces (id) ON DELETE CASCADE,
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

CREATE INDEX idx_cc_ai_audit_workspace ON cc_ai_audit (workspace_id, created_at DESC);
CREATE INDEX idx_cc_ai_audit_tenant ON cc_ai_audit (tenant_id, created_at DESC);
