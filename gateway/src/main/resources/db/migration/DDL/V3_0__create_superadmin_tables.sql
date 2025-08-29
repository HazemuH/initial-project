-- Set timezone to UTC
SET timezone = 'UTC';

-- Create superadmin_users table
CREATE TABLE IF NOT EXISTS superadmin_users (
    id VARCHAR(64) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    password_changed_at TIMESTAMPTZ NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    last_login_at TIMESTAMPTZ,
    last_login_ip VARCHAR(45),
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    last_failed_attempt_at TIMESTAMPTZ,
    account_locked_at TIMESTAMPTZ,
    account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    force_password_change BOOLEAN NOT NULL DEFAULT false,
    session_timeout_minutes INTEGER NOT NULL DEFAULT 60,
    max_sessions INTEGER NOT NULL DEFAULT 1,
    is_system_user BOOLEAN NOT NULL DEFAULT true,
    deletion_protected BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(128),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(128)
);

-- Create indexes for superadmin_users table
CREATE INDEX IF NOT EXISTS idx_superadmin_users_username ON superadmin_users(username);
CREATE INDEX IF NOT EXISTS idx_superadmin_users_email ON superadmin_users(email);
CREATE INDEX IF NOT EXISTS idx_superadmin_users_account_status ON superadmin_users(account_status);
CREATE INDEX IF NOT EXISTS idx_superadmin_users_is_system_user ON superadmin_users(is_system_user);
CREATE INDEX IF NOT EXISTS idx_superadmin_users_deletion_protected ON superadmin_users(deletion_protected); 