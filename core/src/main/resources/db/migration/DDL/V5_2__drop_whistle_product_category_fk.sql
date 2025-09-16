-- Drop product_category_id from whistle_reports as per latest requirement
SET timezone = 'UTC';

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name='whistle_reports' AND column_name='product_category_id'
    ) THEN
        ALTER TABLE whistle_reports DROP COLUMN product_category_id;
    END IF;
END $$;


