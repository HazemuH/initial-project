-- Cleanup users table for LDAP-only regular user authentication
-- Remove unused password-related and duplicate LDAP/login columns

ALTER TABLE users
    DROP COLUMN IF EXISTS password_hash,
    DROP COLUMN IF EXISTS password_last_changed,
    DROP COLUMN IF EXISTS password_expires_at,
    DROP COLUMN IF EXISTS is_password_change_forced,
    DROP COLUMN IF EXISTS failed_login_attempts,
    DROP COLUMN IF EXISTS last_failed_attempt_at,
    DROP COLUMN IF EXISTS last_ldap_sync,
    DROP COLUMN IF EXISTS ldap_distinguished_name,
    DROP COLUMN IF EXISTS display_name,
    DROP COLUMN IF EXISTS first_name,
    DROP COLUMN IF EXISTS last_name,
    DROP COLUMN IF EXISTS job_title,
    DROP COLUMN IF EXISTS account_status;

-- Align default user_type for regular users
ALTER TABLE users ALTER COLUMN user_type SET DEFAULT 'REGULAR_USER';


