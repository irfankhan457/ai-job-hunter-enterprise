-- Multi-instance scheduler coordination for Interview Intelligence jobs (Part 14.1).

CREATE TABLE IF NOT EXISTS ii_scheduler_locks (
    lock_name       VARCHAR(64) PRIMARY KEY,
    locked_until    TIMESTAMP WITH TIME ZONE NOT NULL,
    locked_by       VARCHAR(128) NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL
);
