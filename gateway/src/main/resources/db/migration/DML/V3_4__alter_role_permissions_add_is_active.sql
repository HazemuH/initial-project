-- Add missing is_active column required by RolePermission mapping
SET timezone = 'UTC';

ALTER TABLE role_permissions 
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT true NOT NULL; 