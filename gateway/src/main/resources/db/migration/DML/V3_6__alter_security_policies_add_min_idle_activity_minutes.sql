-- Add missing min_idle_activity_minutes to security_policies
SET timezone = 'UTC';

ALTER TABLE security_policies 
    ADD COLUMN IF NOT EXISTS min_idle_activity_minutes INTEGER DEFAULT 15 NOT NULL; 