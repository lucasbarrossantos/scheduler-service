-- =========================
-- Extensões
-- =========================
CREATE EXTENSION IF NOT EXISTS "pgcrypto";   -- gen_random_uuid()

CREATE TABLE IF NOT EXISTS "scheduler" (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    executed BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(255) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    last_executed_at TIMESTAMP,
    url VARCHAR(255) NOT NULL,
    start_at TIMESTAMP,
    end_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_scheduler_status ON scheduler(status);
CREATE INDEX IF NOT EXISTS idx_scheduler_active ON scheduler(active);