-- Analytics Dashboard (ad_*) — Phase 16.3

CREATE TABLE ad_dashboard_snapshots (
    id              UUID PRIMARY KEY,
    tenant_id       UUID         NOT NULL,
    owner_user_id   UUID         NOT NULL,
    snapshot_type   VARCHAR(64)  NOT NULL,
    title           VARCHAR(300),
    payload_json    TEXT         NOT NULL,
    period_from     TIMESTAMP WITH TIME ZONE,
    period_to       TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at      TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_ad_snapshots_owner ON ad_dashboard_snapshots (tenant_id, owner_user_id, created_at DESC)
    WHERE deleted_at IS NULL;
CREATE INDEX idx_ad_snapshots_type ON ad_dashboard_snapshots (tenant_id, owner_user_id, snapshot_type)
    WHERE deleted_at IS NULL;
