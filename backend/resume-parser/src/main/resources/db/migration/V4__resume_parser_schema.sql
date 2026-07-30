-- Resume Parser results (rp_*). Content always sourced from Document Platform (dp_documents).

CREATE TABLE rp_parse_results (
    id                  UUID PRIMARY KEY,
    tenant_id           UUID         NOT NULL,
    owner_user_id       UUID         NOT NULL,
    document_id         UUID         NOT NULL,
    status              VARCHAR(32)  NOT NULL,
    content_type        VARCHAR(120) NOT NULL,
    parser_adapter      VARCHAR(64)  NOT NULL,
    confidence_score    DOUBLE PRECISION NOT NULL,
    raw_text_length     INTEGER      NOT NULL,
    duration_ms         BIGINT       NOT NULL,
    warnings_json       TEXT,
    metadata_json       TEXT,
    result_json         TEXT         NOT NULL,
    profile_id          UUID,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_rp_parse_tenant ON rp_parse_results (tenant_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_rp_parse_document ON rp_parse_results (document_id);
CREATE INDEX idx_rp_parse_owner ON rp_parse_results (tenant_id, owner_user_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_rp_parse_status ON rp_parse_results (tenant_id, status) WHERE deleted_at IS NULL;
