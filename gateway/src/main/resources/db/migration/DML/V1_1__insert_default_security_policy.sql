-- Insert default security policy
INSERT INTO security_policies (
    id,
    policy_name,
    max_failed_attempts,
    min_idle_time_minutes,
    account_lockout_duration_minutes,
    password_expiry_days,
    session_timeout_minutes,
    refresh_token_validity_days,
    access_token_validity_minutes,
    is_active,
    created_by
) VALUES (
    gen_random_uuid()::VARCHAR(64),
    'DEFAULT_POLICY',
    5,  -- max_failed_attempts
    15, -- min_idle_time_minutes
    30, -- account_lockout_duration_minutes
    90, -- password_expiry_days
    15, -- session_timeout_minutes
    14, -- refresh_token_validity_days
    15, -- access_token_validity_minutes
    true,
    'SYSTEM'
) ON CONFLICT (policy_name) DO NOTHING; 