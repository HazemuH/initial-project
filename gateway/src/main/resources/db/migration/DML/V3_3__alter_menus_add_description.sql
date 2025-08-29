-- Align menus table with Menu entity columns
SET timezone = 'UTC';

-- Add missing columns if they don't exist
ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS description VARCHAR(500);

ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS display_name VARCHAR(200);

ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS icon VARCHAR(100);

ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS display_order INTEGER DEFAULT 0;

ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS parent_id VARCHAR(64);

ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS requires_authentication BOOLEAN DEFAULT true NOT NULL;

ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS target VARCHAR(50) DEFAULT '_self';

ALTER TABLE menus 
    ADD COLUMN IF NOT EXISTS external_url VARCHAR(512);

-- Add foreign key for parent relation if applicable
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_menu_parent' AND table_name = 'menus'
    ) THEN
        ALTER TABLE menus 
            ADD CONSTRAINT fk_menu_parent FOREIGN KEY (parent_id) REFERENCES menus(id) ON DELETE SET NULL;
    END IF;
END$$; 