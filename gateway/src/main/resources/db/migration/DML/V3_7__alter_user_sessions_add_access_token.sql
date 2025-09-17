-- Add access_token to user_sessions for token auditing if needed
SET timezone = 'UTC';

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS access_token VARCHAR(2048); 