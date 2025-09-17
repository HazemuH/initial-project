-- Add session_id to user_sessions and enforce uniqueness
SET timezone = 'UTC';

ALTER TABLE user_sessions 
    ADD COLUMN IF NOT EXISTS session_id VARCHAR(255);

-- Create unique index for session_id
CREATE UNIQUE INDEX IF NOT EXISTS idx_user_session_session_id ON user_sessions(session_id);

-- Enforce NOT NULL if possible (will fail if nulls exist; adjust as needed)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name='user_sessions' AND column_name='session_id' AND is_nullable='NO'
    ) THEN
        ALTER TABLE user_sessions ALTER COLUMN session_id SET NOT NULL;
    END IF;
END$$; 