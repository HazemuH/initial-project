-- Link field_classification to product and field_masters
ALTER TABLE field_classification
    ADD COLUMN IF NOT EXISTS product_id VARCHAR(64),
    ADD COLUMN IF NOT EXISTS field_master_id VARCHAR(64);

-- Foreign keys
DO $$ BEGIN
    ALTER TABLE field_classification
        ADD CONSTRAINT fk_field_classification_product
        FOREIGN KEY (product_id) REFERENCES products(id);
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    ALTER TABLE field_classification
        ADD CONSTRAINT fk_field_classification_field_master
        FOREIGN KEY (field_master_id) REFERENCES field_masters(id);
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Unique index to avoid duplicates per product/field
CREATE UNIQUE INDEX IF NOT EXISTS ux_field_classification_product_field
    ON field_classification(product_id, field_master_id);

-- Helper index on field_path for legacy lookups
CREATE INDEX IF NOT EXISTS ix_field_classification_field_path
    ON field_classification(field_path);


