-- Align users table with GatewayUser and Auth User entities
SET timezone = 'UTC';

-- Core identity fields
ALTER TABLE users ADD COLUMN IF NOT EXISTS display_name VARCHAR(255);
ALTER TABLE users ADD COLUMN IF NOT EXISTS first_name VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_name VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS job_title VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS phone_number VARCHAR(20);

-- Password fields (both models)
ALTER TABLE users ADD COLUMN IF NOT EXISTS password_hash VARCHAR(255);
ALTER TABLE users ADD COLUMN IF NOT EXISTS password_last_changed TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN IF NOT EXISTS password_expires_at TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_password_change_forced BOOLEAN DEFAULT false;

-- Login/security tracking
ALTER TABLE users ADD COLUMN IF NOT EXISTS failed_login_attempts INTEGER DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_failed_attempt_at TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN IF NOT EXISTS account_locked_at TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_login_at TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_login_ip VARCHAR(45);

-- LDAP and misc
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_ldap_sync TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN IF NOT EXISTS ldap_distinguished_name VARCHAR(500);

-- Enums as strings
ALTER TABLE users ADD COLUMN IF NOT EXISTS account_status VARCHAR(50) DEFAULT 'ACTIVE';
-- Ensure user_type shape matches GatewayUser
ALTER TABLE users ALTER COLUMN user_type TYPE VARCHAR(50);
ALTER TABLE users ALTER COLUMN user_type SET DEFAULT 'REGULAR'; 