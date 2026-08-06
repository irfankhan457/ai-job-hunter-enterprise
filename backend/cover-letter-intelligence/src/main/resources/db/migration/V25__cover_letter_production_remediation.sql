-- Cover Letter Intelligence production remediation (Phase 16.5.1)
-- Idempotency keys for write operations; supports retention-ready history tables (already indexed).

CREATE TABLE cl_idempotency_keys (
    id                      UUID PRIMARY KEY,
    tenant_id               UUID         NOT NULL,
    owner_user_id           UUID         NOT NULL,
    operation               VARCHAR(64)  NOT NULL,
    idempotency_key         VARCHAR(128) NOT NULL,
    workspace_id            UUID,
    response_json           TEXT         NOT NULL,
    http_status             INTEGER      NOT NULL DEFAULT 200,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_cl_idempotency UNIQUE (tenant_id, owner_user_id, operation, idempotency_key)
);

CREATE INDEX idx_cl_idempotency_workspace ON cl_idempotency_keys (workspace_id, created_at DESC);
CREATE INDEX idx_cl_idempotency_created ON cl_idempotency_keys (tenant_id, created_at);

-- Retention helpers: ensure created_at indexes exist for purge-by-age
CREATE INDEX IF NOT EXISTS idx_cl_reviews_created ON cl_reviews (tenant_id, created_at);
CREATE INDEX IF NOT EXISTS idx_cl_ats_created ON cl_ats_evaluations (tenant_id, created_at);
CREATE INDEX IF NOT EXISTS idx_cl_optimizations_created ON cl_optimizations (tenant_id, created_at);
CREATE INDEX IF NOT EXISTS idx_cl_ai_audit_created_tenant ON cl_ai_audit (tenant_id, created_at);
