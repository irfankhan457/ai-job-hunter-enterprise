-- AI Job Hunter Enterprise — initial schema

CREATE TABLE tenants (
    id              UUID PRIMARY KEY,
    slug            VARCHAR(64)  NOT NULL UNIQUE,
    name            VARCHAR(200) NOT NULL,
    status          VARCHAR(32)  NOT NULL,
    plan_code       VARCHAR(64)  NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE  NOT NULL,
    deleted_at      TIMESTAMP WITH TIME ZONE
);

CREATE TABLE users (
    id              UUID PRIMARY KEY,
    tenant_id       UUID         NOT NULL REFERENCES tenants(id),
    email           VARCHAR(320) NOT NULL UNIQUE,
    password_hash   VARCHAR(200) NOT NULL,
    full_name       VARCHAR(200) NOT NULL,
    status          VARCHAR(32)  NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE  NOT NULL,
    deleted_at      TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_users_tenant ON users(tenant_id);

CREATE TABLE user_roles (
    user_id UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role    VARCHAR(64)  NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE TABLE refresh_tokens (
    id          UUID PRIMARY KEY,
    user_id     UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tenant_id   UUID         NOT NULL REFERENCES tenants(id),
    token_hash  VARCHAR(128) NOT NULL UNIQUE,
    expires_at  TIMESTAMP WITH TIME ZONE  NOT NULL,
    revoked_at  TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE  NOT NULL
);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);

CREATE TABLE candidate_profiles (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL REFERENCES tenants(id),
    user_id             UUID         NOT NULL UNIQUE REFERENCES users(id),
    headline            VARCHAR(300),
    summary             TEXT,
    location            VARCHAR(200),
    remote_preference   VARCHAR(32)  NOT NULL,
    seniority           VARCHAR(32)  NOT NULL,
    desired_salary_min  INTEGER,
    desired_salary_max  INTEGER,
    salary_currency     VARCHAR(8),
    resume_text         TEXT,
    created_at          TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE  NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_profiles_tenant ON candidate_profiles(tenant_id);

CREATE TABLE profile_skills (
    id           UUID PRIMARY KEY,
    profile_id   UUID         NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    name         VARCHAR(120) NOT NULL,
    proficiency  VARCHAR(32)  NOT NULL,
    sort_order   INTEGER      NOT NULL
);
CREATE INDEX idx_profile_skills_profile ON profile_skills(profile_id);

CREATE TABLE work_experiences (
    id           UUID PRIMARY KEY,
    profile_id   UUID         NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    title        VARCHAR(200) NOT NULL,
    company      VARCHAR(200) NOT NULL,
    location     VARCHAR(200),
    start_date   DATE,
    end_date     DATE,
    is_current   BOOLEAN      NOT NULL DEFAULT FALSE,
    description  TEXT,
    sort_order   INTEGER      NOT NULL
);
CREATE INDEX idx_work_exp_profile ON work_experiences(profile_id);

CREATE TABLE educations (
    id            UUID PRIMARY KEY,
    profile_id    UUID         NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    institution   VARCHAR(200) NOT NULL,
    degree        VARCHAR(200),
    field_of_study VARCHAR(200),
    start_date    DATE,
    end_date      DATE,
    sort_order    INTEGER      NOT NULL
);
CREATE INDEX idx_educations_profile ON educations(profile_id);

CREATE TABLE job_sources (
    id                 UUID PRIMARY KEY,
    tenant_id          UUID         NOT NULL REFERENCES tenants(id),
    name               VARCHAR(200) NOT NULL,
    type               VARCHAR(32)  NOT NULL,
    status             VARCHAR(32)  NOT NULL,
    config_json        TEXT         NOT NULL,
    last_synced_at     TIMESTAMP WITH TIME ZONE,
    last_error         TEXT,
    last_import_count  INTEGER,
    created_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    deleted_at         TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_job_sources_tenant ON job_sources(tenant_id);

CREATE TABLE job_postings (
    id               UUID PRIMARY KEY,
    tenant_id        UUID         NOT NULL REFERENCES tenants(id),
    source_id        UUID         REFERENCES job_sources(id),
    external_id      VARCHAR(500),
    title            VARCHAR(400) NOT NULL,
    company          VARCHAR(300) NOT NULL,
    location         VARCHAR(300),
    remote_allowed   BOOLEAN      NOT NULL DEFAULT FALSE,
    seniority        VARCHAR(64),
    employment_type  VARCHAR(64),
    salary_min       INTEGER,
    salary_max       INTEGER,
    salary_currency  VARCHAR(8),
    description      TEXT         NOT NULL,
    apply_url        VARCHAR(1000),
    skills_text      TEXT,
    content_hash     VARCHAR(64)  NOT NULL,
    posted_at        TIMESTAMP WITH TIME ZONE,
    raw_payload      TEXT,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    deleted_at       TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_job_tenant_hash UNIQUE (tenant_id, content_hash)
);
CREATE INDEX idx_jobs_tenant_active ON job_postings(tenant_id, active);
CREATE INDEX idx_jobs_tenant_external ON job_postings(tenant_id, external_id);
CREATE INDEX idx_jobs_title ON job_postings(tenant_id, title);

CREATE TABLE job_matches (
    id               UUID PRIMARY KEY,
    tenant_id        UUID         NOT NULL REFERENCES tenants(id),
    profile_id       UUID         NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    job_id           UUID         NOT NULL REFERENCES job_postings(id) ON DELETE CASCADE,
    score            DOUBLE PRECISION NOT NULL,
    explanation      TEXT,
    score_breakdown  TEXT,
    status           VARCHAR(32)  NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    deleted_at       TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_match_profile_job UNIQUE (tenant_id, profile_id, job_id)
);
CREATE INDEX idx_matches_profile_score ON job_matches(tenant_id, profile_id, score DESC);

CREATE TABLE applications (
    id                        UUID PRIMARY KEY,
    tenant_id                 UUID         NOT NULL REFERENCES tenants(id),
    profile_id                UUID         NOT NULL REFERENCES candidate_profiles(id),
    user_id                   UUID         NOT NULL REFERENCES users(id),
    job_id                    UUID         NOT NULL REFERENCES job_postings(id),
    stage                     VARCHAR(32)  NOT NULL,
    notes                     TEXT,
    applied_at                TIMESTAMP WITH TIME ZONE,
    resume_document_id        UUID,
    cover_letter_document_id  UUID,
    created_at                TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at                TIMESTAMP WITH TIME ZONE  NOT NULL,
    deleted_at                TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_app_user_job UNIQUE (tenant_id, user_id, job_id)
);
CREATE INDEX idx_applications_user_stage ON applications(tenant_id, user_id, stage);

CREATE TABLE application_events (
    id              UUID PRIMARY KEY,
    application_id  UUID         NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    tenant_id       UUID         NOT NULL REFERENCES tenants(id),
    actor_user_id   UUID         NOT NULL REFERENCES users(id),
    from_stage      VARCHAR(32),
    to_stage        VARCHAR(32)  NOT NULL,
    note            TEXT,
    created_at      TIMESTAMP WITH TIME ZONE  NOT NULL
);
CREATE INDEX idx_app_events_app ON application_events(application_id, created_at);

CREATE TABLE generated_documents (
    id           UUID PRIMARY KEY,
    tenant_id    UUID         NOT NULL REFERENCES tenants(id),
    profile_id   UUID         NOT NULL REFERENCES candidate_profiles(id),
    user_id      UUID         NOT NULL REFERENCES users(id),
    job_id       UUID         REFERENCES job_postings(id),
    type         VARCHAR(32)  NOT NULL,
    status       VARCHAR(32)  NOT NULL,
    content      TEXT         NOT NULL,
    version      INTEGER      NOT NULL,
    model_used   VARCHAR(128),
    created_at   TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE  NOT NULL,
    deleted_at   TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_gen_docs_user ON generated_documents(tenant_id, user_id, created_at DESC);

CREATE TABLE notifications (
    id            UUID PRIMARY KEY,
    tenant_id     UUID         NOT NULL REFERENCES tenants(id),
    user_id       UUID         NOT NULL REFERENCES users(id),
    type          VARCHAR(64)  NOT NULL,
    title         VARCHAR(500) NOT NULL,
    payload_json  TEXT,
    read_at       TIMESTAMP WITH TIME ZONE,
    created_at    TIMESTAMP WITH TIME ZONE  NOT NULL
);
CREATE INDEX idx_notifications_user ON notifications(tenant_id, user_id, created_at DESC);

CREATE TABLE subscription_plans (
    code               VARCHAR(64) PRIMARY KEY,
    name               VARCHAR(120) NOT NULL,
    max_members        INTEGER      NOT NULL,
    monthly_ai_tokens  BIGINT       NOT NULL,
    max_job_sources    INTEGER      NOT NULL,
    active             BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE tenant_subscriptions (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL UNIQUE REFERENCES tenants(id),
    plan_code               VARCHAR(64)  NOT NULL REFERENCES subscription_plans(code),
    status                  VARCHAR(32)  NOT NULL,
    current_period_start    TIMESTAMP WITH TIME ZONE  NOT NULL,
    current_period_end      TIMESTAMP WITH TIME ZONE  NOT NULL,
    stripe_customer_id      VARCHAR(128),
    stripe_subscription_id  VARCHAR(128)
);

CREATE TABLE ai_usage_events (
    id                 UUID PRIMARY KEY,
    tenant_id          UUID         NOT NULL REFERENCES tenants(id),
    feature            VARCHAR(64)  NOT NULL,
    model              VARCHAR(128) NOT NULL,
    provider           VARCHAR(64)  NOT NULL,
    prompt_tokens      INTEGER      NOT NULL,
    completion_tokens  INTEGER      NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE  NOT NULL
);
CREATE INDEX idx_ai_usage_tenant_created ON ai_usage_events(tenant_id, created_at);

INSERT INTO subscription_plans (code, name, max_members, monthly_ai_tokens, max_job_sources, active) VALUES
    ('free',       'Free',       3,   50000,   2,  TRUE),
    ('pro',        'Pro',        25,  500000,  20, TRUE),
    ('enterprise', 'Enterprise', 500, 5000000, 200, TRUE);
