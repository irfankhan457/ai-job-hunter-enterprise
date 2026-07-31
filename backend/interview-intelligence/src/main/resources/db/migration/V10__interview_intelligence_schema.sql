-- Interview Intelligence (ii_*) — prep workspaces, questions, mocks, learning, audit.
-- Soft-delete via deleted_at. Does not mutate profile/job/application rows.

CREATE TABLE ii_prep_workspaces (
    id                          UUID PRIMARY KEY,
    tenant_id                   UUID         NOT NULL,
    owner_user_id               UUID         NOT NULL,
    profile_id                  UUID         NOT NULL,
    job_id                      UUID         NOT NULL,
    application_id              UUID,
    status                      VARCHAR(32)  NOT NULL,
    ai_status                   VARCHAR(16)  NOT NULL DEFAULT 'NONE',
    readiness_score             DOUBLE PRECISION NOT NULL DEFAULT 0,
    readiness_breakdown_json    TEXT,
    company_context_json        TEXT,
    interview_meta_json         TEXT,
    row_version                 BIGINT       NOT NULL DEFAULT 0,
    created_at                  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at                  TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at                  TIMESTAMP WITH TIME ZONE
);

CREATE UNIQUE INDEX uq_ii_prep_active_profile_job
    ON ii_prep_workspaces (tenant_id, profile_id, job_id)
    WHERE deleted_at IS NULL AND status <> 'ARCHIVED';

CREATE INDEX idx_ii_prep_owner
    ON ii_prep_workspaces (tenant_id, owner_user_id, updated_at DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_ii_prep_application
    ON ii_prep_workspaces (application_id)
    WHERE application_id IS NOT NULL AND deleted_at IS NULL;

CREATE TABLE ii_questions (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    workspace_id        UUID         NOT NULL REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE,
    category            VARCHAR(32)  NOT NULL,
    difficulty          VARCHAR(16)  NOT NULL,
    body                TEXT         NOT NULL,
    tags_json           TEXT,
    source              VARCHAR(16)  NOT NULL,
    confidence          VARCHAR(16)  NOT NULL,
    rank_order          INTEGER      NOT NULL DEFAULT 0,
    favorite_flag       BOOLEAN      NOT NULL DEFAULT FALSE,
    prepared_flag       BOOLEAN      NOT NULL DEFAULT FALSE,
    hidden_flag         BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ii_questions_workspace
    ON ii_questions (workspace_id, category, rank_order)
    WHERE deleted_at IS NULL;

CREATE TABLE ii_model_answers (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    question_id         UUID         NOT NULL UNIQUE REFERENCES ii_questions (id) ON DELETE CASCADE,
    outline_json        TEXT,
    body                TEXT         NOT NULL,
    why_good_json       TEXT,
    confidence          VARCHAR(16)  NOT NULL,
    ai_provider         VARCHAR(64),
    prompt_name         VARCHAR(120),
    prompt_version      VARCHAR(32),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE TABLE ii_practice_answers (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    question_id         UUID         NOT NULL REFERENCES ii_questions (id) ON DELETE CASCADE,
    author_user_id      UUID         NOT NULL,
    answer_text         TEXT         NOT NULL,
    total_score         DOUBLE PRECISION,
    rubric_json         TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ii_practice_question
    ON ii_practice_answers (question_id, created_at DESC)
    WHERE deleted_at IS NULL;

CREATE TABLE ii_weaknesses (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    workspace_id        UUID         NOT NULL REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE,
    topic               VARCHAR(200) NOT NULL,
    severity            VARCHAR(16)  NOT NULL,
    evidence_json       TEXT,
    source              VARCHAR(32)  NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ii_weaknesses_workspace
    ON ii_weaknesses (workspace_id)
    WHERE deleted_at IS NULL;

CREATE TABLE ii_learning_items (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    workspace_id            UUID         NOT NULL REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE,
    topic                   VARCHAR(200) NOT NULL,
    priority                INTEGER      NOT NULL DEFAULT 0,
    est_minutes             INTEGER      NOT NULL DEFAULT 30,
    status                  VARCHAR(16)  NOT NULL,
    related_question_ids_json TEXT,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at              TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ii_learning_workspace
    ON ii_learning_items (workspace_id, priority)
    WHERE deleted_at IS NULL;

CREATE TABLE ii_mock_sessions (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    workspace_id        UUID         NOT NULL REFERENCES ii_prep_workspaces (id) ON DELETE CASCADE,
    owner_user_id       UUID         NOT NULL,
    mode                VARCHAR(16)  NOT NULL,
    status              VARCHAR(16)  NOT NULL,
    overall_score       DOUBLE PRECISION,
    config_json         TEXT,
    started_at          TIMESTAMP WITH TIME ZONE,
    completed_at        TIMESTAMP WITH TIME ZONE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ii_mocks_workspace
    ON ii_mock_sessions (workspace_id, created_at DESC)
    WHERE deleted_at IS NULL;

CREATE TABLE ii_mock_items (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    session_id          UUID         NOT NULL REFERENCES ii_mock_sessions (id) ON DELETE CASCADE,
    question_id         UUID,
    ordinal             INTEGER      NOT NULL,
    question_snapshot   TEXT         NOT NULL,
    time_limit_sec      INTEGER,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ii_mock_items_session
    ON ii_mock_items (session_id, ordinal);

CREATE TABLE ii_mock_answers (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    session_id          UUID         NOT NULL REFERENCES ii_mock_sessions (id) ON DELETE CASCADE,
    mock_item_id        UUID         NOT NULL UNIQUE REFERENCES ii_mock_items (id) ON DELETE CASCADE,
    answer_text         TEXT         NOT NULL,
    duration_sec        INTEGER,
    score               DOUBLE PRECISION,
    feedback_json       TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ii_mock_answers_session
    ON ii_mock_answers (session_id);

CREATE TABLE ii_ai_audit (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    workspace_id        UUID,
    session_id          UUID,
    action              VARCHAR(64)  NOT NULL,
    provider_id         VARCHAR(64),
    prompt_name         VARCHAR(120),
    prompt_version      VARCHAR(32),
    request_id          VARCHAR(64),
    tokens_used         INTEGER,
    detail              TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_ii_ai_audit_workspace
    ON ii_ai_audit (workspace_id, created_at DESC);

CREATE INDEX idx_ii_ai_audit_tenant
    ON ii_ai_audit (tenant_id, created_at DESC);
