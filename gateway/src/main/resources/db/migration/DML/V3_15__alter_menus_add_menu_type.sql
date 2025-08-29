-- Align menus table with Menu entity: add menu_type column
SET timezone = 'UTC';

ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS menu_type VARCHAR(50);

-- Backfill default value for existing rows
UPDATE menus SET menu_type = 'MENU' WHERE menu_type IS NULL; 