-- Add missing is_default_policy column to security_policies
SET timezone = 'UTC';

ALTER TABLE security_policies 
    ADD COLUMN IF NOT EXISTS is_default_policy BOOLEAN DEFAULT false NOT NULL; 