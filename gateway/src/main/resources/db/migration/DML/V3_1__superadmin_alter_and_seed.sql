-- Set timezone to UTC
SET timezone = 'UTC';

-- Update security_policies table to add superadmin-specific fields
ALTER TABLE security_policies 
ADD COLUMN IF NOT EXISTS superadmin_max_failed_attempts INTEGER DEFAULT 3,
ADD COLUMN IF NOT EXISTS superadmin_session_timeout_minutes INTEGER DEFAULT 60,
ADD COLUMN IF NOT EXISTS ldap_connection_timeout_ms INTEGER DEFAULT 5000,
ADD COLUMN IF NOT EXISTS ldap_read_timeout_ms INTEGER DEFAULT 10000,
ADD COLUMN IF NOT EXISTS enable_forgot_password BOOLEAN DEFAULT false,
ADD COLUMN IF NOT EXISTS enable_user_password_change BOOLEAN DEFAULT false,
ADD COLUMN IF NOT EXISTS enable_admin_password_reset BOOLEAN DEFAULT true,
ADD COLUMN IF NOT EXISTS password_min_length INTEGER DEFAULT 8,
ADD COLUMN IF NOT EXISTS account_lockout_minutes INTEGER DEFAULT 30,
ADD COLUMN IF NOT EXISTS policy_description TEXT;

-- Insert default superadmin user (password: Admin@123)
INSERT INTO superadmin_users (
    id, username, email, full_name, password_hash, 
    password_changed_at, account_status, is_system_user, deletion_protected,
    created_by, updated_by
) VALUES (
    'superadmin-001',
    'superadmin',
    'superadmin@biomedilab.co.id',
    'System Super Administrator',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KqKqKq', -- Admin@123
    CURRENT_TIMESTAMP AT TIME ZONE 'UTC',
    'ACTIVE',
    true,
    true,
    'SYSTEM',
    'SYSTEM'
) ON CONFLICT (username) DO NOTHING;

-- Insert default security policy with superadmin rules
INSERT INTO security_policies (
    id, policy_name, policy_description, max_failed_attempts, session_timeout_minutes,
    access_token_validity_minutes, refresh_token_validity_days, min_idle_time_minutes,
    password_min_length, password_expiry_days, account_lockout_minutes,
    superadmin_max_failed_attempts, superadmin_session_timeout_minutes,
    ldap_connection_timeout_ms, ldap_read_timeout_ms, enable_forgot_password, enable_user_password_change,
    enable_admin_password_reset, is_active, created_by, updated_by
) VALUES (
    'security-policy-001',
    'DEFAULT_SUPERADMIN_POLICY',
    'Default security policy for superadmin and regular users with enhanced superadmin security',
    5, 15, 15, 14, 15, 8, 90, 30,
    3, 60, 5000, 10000, false, false, true, true, 'SYSTEM', 'SYSTEM'
) ON CONFLICT (policy_name) DO NOTHING;

-- Add constraints to ensure superadmin security
ALTER TABLE superadmin_users 
ADD CONSTRAINT chk_superadmin_account_status 
CHECK (account_status IN ('ACTIVE', 'LOCKED', 'DISABLED', 'EXPIRED')),
ADD CONSTRAINT chk_superadmin_failed_attempts 
CHECK (failed_login_attempts >= 0),
ADD CONSTRAINT chk_superadmin_session_timeout 
CHECK (session_timeout_minutes >= 15 AND session_timeout_minutes <= 480),
ADD CONSTRAINT chk_superadmin_max_sessions 
CHECK (max_sessions >= 1 AND max_sessions <= 5);

-- Add comments for documentation
COMMENT ON TABLE superadmin_users IS 'Dedicated table for superadmin users with enhanced security';
COMMENT ON COLUMN superadmin_users.username IS 'Unique username for superadmin (cannot be deleted)';
COMMENT ON COLUMN superadmin_users.is_system_user IS 'Indicates if this is a system user that cannot be deactivated';
COMMENT ON COLUMN superadmin_users.deletion_protected IS 'Indicates if this user cannot be deleted';
COMMENT ON COLUMN superadmin_users.account_status IS 'Current status of the superadmin account';
COMMENT ON COLUMN superadmin_users.failed_login_attempts IS 'Number of consecutive failed login attempts';
COMMENT ON COLUMN superadmin_users.account_locked_at IS 'Timestamp when account was locked due to failed attempts';
COMMENT ON COLUMN superadmin_users.force_password_change IS 'Indicates if password change is forced';
COMMENT ON COLUMN superadmin_users.session_timeout_minutes IS 'Session timeout in minutes for this superadmin';
COMMENT ON COLUMN superadmin_users.max_sessions IS 'Maximum number of concurrent sessions allowed';

COMMENT ON TABLE security_policies IS 'Security policies for the BIOMEDILAB API system including superadmin-specific rules';
COMMENT ON COLUMN security_policies.superadmin_max_failed_attempts IS 'Maximum failed login attempts for superadmin users';
COMMENT ON COLUMN security_policies.superadmin_session_timeout_minutes IS 'Session timeout in minutes for superadmin users';
COMMENT ON COLUMN security_policies.enable_forgot_password IS 'Whether forgot password functionality is enabled';
COMMENT ON COLUMN security_policies.enable_user_password_change IS 'Whether users can change their own passwords';
COMMENT ON COLUMN security_policies.enable_admin_password_reset IS 'Whether admins can reset user passwords'; 