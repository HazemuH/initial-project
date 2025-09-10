-- Add supervisor reference to users table (self-reference by id)
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS supervisor_user_id VARCHAR(64);

-- Optional: index for lookups
CREATE INDEX IF NOT EXISTS ix_users_supervisor_user_id ON users(supervisor_user_id);


