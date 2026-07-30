-- Application Management Engine (am_*). Soft-delete via deleted_at. Does not mutate profile/job/optimizer rows.

CREATE TABLE am_applications (
    id                          UUID PRIMARY KEY,
    tenant_id                   UUID         NOT NULL,
    owner_user_id               UUID         NOT NULL,
    profile_id                  UUID         NOT NULL,
    job_id                      UUID         NOT NULL,
    resume_optimization_id      UUID,
    cover_letter_ref            UUID,
    status                      VARCHAR(32)  NOT NULL,
    status_version              INTEGER      NOT NULL DEFAULT 1,
    row_version                 BIGINT       NOT NULL DEFAULT 0,
    recruiter_name              VARCHAR(200),
    recruiter_email             VARCHAR(320),
    recruiter_phone             VARCHAR(64),
    recruiter_company           VARCHAR(300),
    applied_at                  TIMESTAMP WITH TIME ZONE,
    interview_count             INTEGER      NOT NULL DEFAULT 0,
    next_interview_at           TIMESTAMP WITH TIME ZONE,
    next_follow_up_at           TIMESTAMP WITH TIME ZONE,
    offer_amount                NUMERIC(14, 2),
    offer_currency              VARCHAR(8),
    offer_deadline              TIMESTAMP WITH TIME ZONE,
    offer_notes                 TEXT,
    rejection_reason            TEXT,
    rejected_at                 TIMESTAMP WITH TIME ZONE,
    withdrawal_reason           TEXT,
    withdrawn_at                TIMESTAMP WITH TIME ZONE,
    title_snapshot              VARCHAR(400),
    company_snapshot            VARCHAR(300),
    metrics_json                TEXT,
    notes_json                  TEXT,
    interviews_json             TEXT,
    follow_ups_json             TEXT,
    created_at                  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at                  TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at                  TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_am_app_profile_job UNIQUE (tenant_id, profile_id, job_id)
);

CREATE INDEX idx_am_app_tenant ON am_applications (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_am_app_owner ON am_applications (tenant_id, owner_user_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_am_app_profile ON am_applications (tenant_id, profile_id, created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_am_app_job ON am_applications (job_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_am_app_status ON am_applications (tenant_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_am_app_follow_up ON am_applications (tenant_id, next_follow_up_at) WHERE deleted_at IS NULL;

CREATE TABLE am_timeline (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    application_id      UUID         NOT NULL REFERENCES am_applications (id) ON DELETE CASCADE,
    event_type          VARCHAR(64)  NOT NULL,
    from_status         VARCHAR(32),
    to_status           VARCHAR(32),
    detail              TEXT,
    actor_user_id       UUID,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_am_timeline_app ON am_timeline (application_id, created_at DESC);

CREATE TABLE am_activity (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    application_id      UUID         NOT NULL REFERENCES am_applications (id) ON DELETE CASCADE,
    activity_type       VARCHAR(64)  NOT NULL,
    summary             TEXT         NOT NULL,
    payload_json        TEXT,
    actor_user_id       UUID,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_am_activity_app ON am_activity (application_id, created_at DESC);

CREATE TABLE am_audit (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    application_id      UUID         NOT NULL REFERENCES am_applications (id) ON DELETE CASCADE,
    action              VARCHAR(64)  NOT NULL,
    actor_user_id       UUID,
    detail              TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_am_audit_app ON am_audit (application_id, created_at DESC);

CREATE TABLE am_analytics_events (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    application_id      UUID,
    event_name          VARCHAR(120) NOT NULL,
    payload_json        TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_am_analytics_tenant ON am_analytics_events (tenant_id, created_at DESC);
CREATE INDEX idx_am_analytics_app ON am_analytics_events (application_id, created_at DESC);
