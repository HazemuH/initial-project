-- Add failed_attempts_at column to users table to match entity
SET timezone = 'UTC';

ALTER TABLE users 
    ADD COLUMN IF NOT EXISTS failed_attempts_at TIMESTAMPTZ; 