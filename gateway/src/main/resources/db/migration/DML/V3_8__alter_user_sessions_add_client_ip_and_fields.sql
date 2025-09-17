-- Align user_sessions table with expected fields
SET timezone = 'UTC';

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS client_ip VARCHAR(45);

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS user_agent VARCHAR(500);

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS login_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL;

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS last_activity_at TIMESTAMPTZ;

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS logout_at TIMESTAMPTZ;

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS logout_reason VARCHAR(100);

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS session_type VARCHAR(50);

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS device_info VARCHAR(500);

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS location_info VARCHAR(500); 