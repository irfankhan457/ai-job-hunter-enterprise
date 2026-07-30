-- Profile Intelligence (Candidate Intelligence Engine)
-- Canonical candidate profile schema (pi_*). Independent of legacy candidate_profiles.

CREATE TABLE pi_profiles (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    user_id             UUID         NOT NULL,
    display_name        VARCHAR(200) NOT NULL,
    headline            VARCHAR(300),
    summary             TEXT,
    email               VARCHAR(320),
    phone               VARCHAR(40),
    location            VARCHAR(200),
    country_code        VARCHAR(8),
    seniority           VARCHAR(32)  NOT NULL DEFAULT 'MID',
    years_experience    INTEGER,
    open_to_work        BOOLEAN      NOT NULL DEFAULT TRUE,
    profile_version     INTEGER      NOT NULL DEFAULT 1,
    row_version         BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_pi_profiles_tenant_user UNIQUE (tenant_id, user_id)
);

CREATE INDEX idx_pi_profiles_tenant ON pi_profiles (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_pi_profiles_user ON pi_profiles (user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_pi_profiles_tenant_open ON pi_profiles (tenant_id, open_to_work) WHERE deleted_at IS NULL;

CREATE TABLE pi_skills (
    id              UUID PRIMARY KEY,
    profile_id      UUID         NOT NULL REFERENCES pi_profiles (id) ON DELETE CASCADE,
    name            VARCHAR(120) NOT NULL,
    category        VARCHAR(80),
    proficiency     VARCHAR(32)  NOT NULL DEFAULT 'INTERMEDIATE',
    years_used      INTEGER,
    sort_order      INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX idx_pi_skills_profile ON pi_skills (profile_id);
CREATE INDEX idx_pi_skills_name ON pi_skills (profile_id, lower(name));

CREATE TABLE pi_experiences (
    id              UUID PRIMARY KEY,
    profile_id      UUID         NOT NULL REFERENCES pi_profiles (id) ON DELETE CASCADE,
    title           VARCHAR(200) NOT NULL,
    company         VARCHAR(200) NOT NULL,
    location        VARCHAR(200),
    employment_type VARCHAR(32),
    start_date      DATE,
    end_date        DATE,
    is_current      BOOLEAN      NOT NULL DEFAULT FALSE,
    description     TEXT,
    sort_order      INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX idx_pi_experiences_profile ON pi_experiences (profile_id);
CREATE INDEX idx_pi_experiences_company ON pi_experiences (profile_id, company);

CREATE TABLE pi_educations (
    id              UUID PRIMARY KEY,
    profile_id      UUID         NOT NULL REFERENCES pi_profiles (id) ON DELETE CASCADE,
    institution     VARCHAR(200) NOT NULL,
    degree          VARCHAR(200),
    field_of_study  VARCHAR(200),
    start_date      DATE,
    end_date        DATE,
    grade           VARCHAR(64),
    description     TEXT,
    sort_order      INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX idx_pi_educations_profile ON pi_educations (profile_id);

CREATE TABLE pi_certifications (
    id              UUID PRIMARY KEY,
    profile_id      UUID         NOT NULL REFERENCES pi_profiles (id) ON DELETE CASCADE,
    name            VARCHAR(200) NOT NULL,
    authority       VARCHAR(200),
    credential_id   VARCHAR(120),
    credential_url  VARCHAR(1000),
    issued_on       DATE,
    expires_on      DATE,
    sort_order      INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX idx_pi_certifications_profile ON pi_certifications (profile_id);

CREATE TABLE pi_projects (
    id              UUID PRIMARY KEY,
    profile_id      UUID         NOT NULL REFERENCES pi_profiles (id) ON DELETE CASCADE,
    name            VARCHAR(200) NOT NULL,
    description     TEXT,
    role            VARCHAR(120),
    url             VARCHAR(1000),
    technologies    TEXT,
    start_date      DATE,
    end_date        DATE,
    sort_order      INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX idx_pi_projects_profile ON pi_projects (profile_id);

CREATE TABLE pi_languages (
    id              UUID PRIMARY KEY,
    profile_id      UUID         NOT NULL REFERENCES pi_profiles (id) ON DELETE CASCADE,
    name            VARCHAR(80)  NOT NULL,
    proficiency     VARCHAR(32)  NOT NULL DEFAULT 'PROFESSIONAL',
    sort_order      INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX idx_pi_languages_profile ON pi_languages (profile_id);

CREATE TABLE pi_social_links (
    id              UUID PRIMARY KEY,
    profile_id      UUID         NOT NULL REFERENCES pi_profiles (id) ON DELETE CASCADE,
    platform        VARCHAR(40)  NOT NULL,
    url             VARCHAR(1000) NOT NULL,
    label           VARCHAR(120),
    sort_order      INTEGER      NOT NULL DEFAULT 0
);
CREATE INDEX idx_pi_social_links_profile ON pi_social_links (profile_id);

CREATE TABLE pi_resume_metadata (
    id                  UUID PRIMARY KEY,
    profile_id          UUID         NOT NULL UNIQUE REFERENCES pi_profiles (id) ON DELETE CASCADE,
    original_file_name  VARCHAR(400),
    content_type        VARCHAR(120),
    storage_key         VARCHAR(500),
    file_size_bytes     BIGINT,
    checksum_sha256     VARCHAR(64),
    page_count          INTEGER,
    language_code       VARCHAR(16),
    uploaded_at         TIMESTAMP WITH TIME ZONE,
    notes               TEXT
);

CREATE TABLE pi_profile_versions (
    id                  UUID PRIMARY KEY,
    profile_id          UUID         NOT NULL REFERENCES pi_profiles (id) ON DELETE CASCADE,
    version_number      INTEGER      NOT NULL,
    snapshot_json       TEXT         NOT NULL,
    change_summary      VARCHAR(500),
    created_by_user_id  UUID,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_pi_profile_version UNIQUE (profile_id, version_number)
);
CREATE INDEX idx_pi_profile_versions_profile ON pi_profile_versions (profile_id, version_number DESC);
