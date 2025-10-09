-- Purpose: Create table for simple system parameters (flat key-value)
-- Rationale: Allow runtime-tunable non-secret configs via CRUD
-- Author: flyway

SET timezone = 'UTC';

CREATE TABLE IF NOT EXISTS system_parameters (
    id VARCHAR(36) PRIMARY KEY,
    param_key VARCHAR(150) NOT NULL,
    type VARCHAR(16) NOT NULL, -- STRING | NUMBER | BOOLEAN | JSON
    value TEXT NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64) DEFAULT 'flyway',
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64) DEFAULT 'flyway',
    CONSTRAINT uq_system_parameters_key UNIQUE (param_key)
);

CREATE INDEX IF NOT EXISTS idx_system_parameters_key ON system_parameters(param_key);
CREATE INDEX IF NOT EXISTS idx_system_parameters_active ON system_parameters(active);


