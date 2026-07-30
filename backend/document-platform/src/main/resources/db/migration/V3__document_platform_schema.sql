-- Document Platform (dp_*) — storage + metadata only; no document parsing.

CREATE TABLE dp_documents (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    owner_user_id       UUID         NOT NULL,
    original_file_name  VARCHAR(400) NOT NULL,
    content_type        VARCHAR(120) NOT NULL,
    extension           VARCHAR(16)  NOT NULL,
    size_bytes          BIGINT       NOT NULL,
    checksum_sha256     VARCHAR(64)  NOT NULL,
    storage_provider    VARCHAR(32)  NOT NULL,
    storage_key         VARCHAR(500) NOT NULL,
    lifecycle_state     VARCHAR(32)  NOT NULL,
    version_number      INTEGER      NOT NULL DEFAULT 1,
    encrypted           BOOLEAN      NOT NULL DEFAULT FALSE,
    compressed          BOOLEAN      NOT NULL DEFAULT FALSE,
    virus_scan_status   VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    content_hash_dup_of UUID,
    row_version         BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE,
    CONSTRAINT ck_dp_documents_size CHECK (size_bytes >= 0)
);

CREATE INDEX idx_dp_documents_tenant ON dp_documents (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_dp_documents_owner ON dp_documents (tenant_id, owner_user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_dp_documents_checksum ON dp_documents (tenant_id, checksum_sha256) WHERE deleted_at IS NULL;
CREATE INDEX idx_dp_documents_lifecycle ON dp_documents (tenant_id, lifecycle_state) WHERE deleted_at IS NULL;
CREATE INDEX idx_dp_documents_storage_key ON dp_documents (storage_provider, storage_key);

CREATE TABLE dp_document_versions (
    id                  UUID PRIMARY KEY,
    document_id         UUID         NOT NULL REFERENCES dp_documents (id) ON DELETE CASCADE,
    version_number      INTEGER      NOT NULL,
    storage_key         VARCHAR(500) NOT NULL,
    size_bytes          BIGINT       NOT NULL,
    checksum_sha256     VARCHAR(64)  NOT NULL,
    content_type        VARCHAR(120) NOT NULL,
    created_by_user_id  UUID,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_dp_document_version UNIQUE (document_id, version_number)
);
CREATE INDEX idx_dp_document_versions_doc ON dp_document_versions (document_id, version_number DESC);

CREATE TABLE dp_download_tokens (
    id              UUID PRIMARY KEY,
    document_id     UUID         NOT NULL REFERENCES dp_documents (id) ON DELETE CASCADE,
    tenant_id       UUID         NOT NULL,
    token_hash      VARCHAR(128) NOT NULL UNIQUE,
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at         TIMESTAMP WITH TIME ZONE,
    created_by      UUID,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_dp_download_tokens_doc ON dp_download_tokens (document_id);
CREATE INDEX idx_dp_download_tokens_exp ON dp_download_tokens (expires_at);

CREATE TABLE dp_document_audit (
    id              UUID PRIMARY KEY,
    document_id     UUID         NOT NULL,
    tenant_id       UUID         NOT NULL,
    actor_user_id   UUID,
    action          VARCHAR(64)  NOT NULL,
    details         TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_dp_document_audit_doc ON dp_document_audit (document_id, created_at DESC);
CREATE INDEX idx_dp_document_audit_tenant ON dp_document_audit (tenant_id, created_at DESC);
