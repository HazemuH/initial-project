-- Create table for system parameters (UTC timestamps)
CREATE TABLE IF NOT EXISTS system_param (
    id VARCHAR(36) PRIMARY KEY,
    group_key VARCHAR(100) NOT NULL,
    param_key VARCHAR(150) NOT NULL,
    param_value TEXT NOT NULL,
    description VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    updated_by VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_system_param_group_key_param_key
    ON system_param(group_key, param_key);


