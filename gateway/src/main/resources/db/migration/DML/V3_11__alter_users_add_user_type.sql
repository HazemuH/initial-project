-- Add user_type to users
SET timezone = 'UTC';

ALTER TABLE users 
    ADD COLUMN IF NOT EXISTS user_type VARCHAR(32) DEFAULT 'REGULAR_USER' NOT NULL; 