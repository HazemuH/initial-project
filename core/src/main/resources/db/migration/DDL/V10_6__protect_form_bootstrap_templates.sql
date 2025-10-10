-- Purpose: Protect form_bootstrap_templates: single active per category, no DELETE (use active=false)
-- Author: flyway
SET timezone = 'UTC';

-- Enforce at most one active template per category via partial unique index
CREATE UNIQUE INDEX IF NOT EXISTS uq_fbt_category_active_true
    ON form_bootstrap_templates(category_code)
    WHERE active = true;

-- Block physical delete operations, force soft inactivation
CREATE OR REPLACE FUNCTION prevent_delete_form_bootstrap_templates() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'Deleting from form_bootstrap_templates is not allowed; set active=false instead.';
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_prevent_delete_fbt ON form_bootstrap_templates;
CREATE TRIGGER trg_prevent_delete_fbt
    BEFORE DELETE ON form_bootstrap_templates
    FOR EACH ROW EXECUTE FUNCTION prevent_delete_form_bootstrap_templates();


