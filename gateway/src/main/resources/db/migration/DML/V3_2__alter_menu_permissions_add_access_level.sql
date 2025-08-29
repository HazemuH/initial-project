-- Ensure columns required by MenuPermission entity exist
SET timezone = 'UTC';

ALTER TABLE menu_permissions 
    ADD COLUMN IF NOT EXISTS is_required BOOLEAN DEFAULT true NOT NULL;

ALTER TABLE menu_permissions 
    ADD COLUMN IF NOT EXISTS access_level VARCHAR(50);

ALTER TABLE menu_permissions 
    ADD COLUMN IF NOT EXISTS description VARCHAR(500); 