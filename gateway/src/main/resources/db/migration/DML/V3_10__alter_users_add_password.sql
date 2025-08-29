-- Add missing password column to users
SET timezone = 'UTC';

ALTER TABLE users 
    ADD COLUMN IF NOT EXISTS password VARCHAR(255); 