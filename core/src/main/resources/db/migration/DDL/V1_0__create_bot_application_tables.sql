-- Create BOT Application Tables
-- Personal Loan (PL) and Credit Card (CC) Application System
-- Version: V1_0 - Following gateway migration naming convention

-- Set timezone to UTC
SET timezone = 'UTC';

-- Products table (PL, CC, etc.)
CREATE TABLE IF NOT EXISTS products (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    code VARCHAR(32) NOT NULL UNIQUE,
    description TEXT,
    category VARCHAR(64),
    is_active BOOLEAN NOT NULL DEFAULT true,
    configuration JSONB,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64)
);

-- Create indexes for products table
CREATE INDEX IF NOT EXISTS idx_products_code ON products (code);
CREATE INDEX IF NOT EXISTS idx_products_category_active ON products (category, is_active);
CREATE INDEX IF NOT EXISTS idx_products_active ON products (is_active);

-- Master Data Sources for dropdown fields
CREATE TABLE IF NOT EXISTS master_data_sources (
    id VARCHAR(64) PRIMARY KEY,
    source_name VARCHAR(128) NOT NULL UNIQUE,
    source_description TEXT,
    endpoint_url VARCHAR(512) NOT NULL,
    endpoint_method VARCHAR(10) NOT NULL DEFAULT 'GET', -- GET, POST
    request_config JSONB,
    response_mapping JSONB,
    cache_enabled BOOLEAN NOT NULL DEFAULT true,
    cache_duration_minutes INTEGER NOT NULL DEFAULT 60,
    fallback_data JSONB,
    is_active BOOLEAN NOT NULL DEFAULT true,
    last_sync_at TIMESTAMPTZ,
    last_error TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64)
);

-- Create indexes for master_data_sources table
CREATE INDEX IF NOT EXISTS idx_master_data_sources_name ON master_data_sources (source_name);
CREATE INDEX IF NOT EXISTS idx_master_data_sources_active ON master_data_sources (is_active);

-- Field Master - Dynamic form field configuration
CREATE TABLE IF NOT EXISTS field_masters (
    id VARCHAR(64) PRIMARY KEY,
    product_id VARCHAR(64) NOT NULL,
    field_name VARCHAR(128) NOT NULL,
    field_type VARCHAR(32) NOT NULL, -- TEXT, NUMBER, EMAIL, PHONE, DATE, SELECT, RADIO, CHECKBOX, FILE, TEXTAREA
    field_category VARCHAR(64),
    description TEXT,
    is_mandatory BOOLEAN NOT NULL DEFAULT false,
    conditional_mandatory JSONB, -- JSON for conditional mandatory rules
    master_data_source_id VARCHAR(64),
    master_data_params JSONB, -- JSON for params to master data source
    customer_step_number INTEGER,
    customer_display_order INTEGER,
    customer_section VARCHAR(128),
    customer_visible BOOLEAN NOT NULL DEFAULT true,
    admin_step_number INTEGER,
    admin_display_order INTEGER,
    admin_section VARCHAR(128),
    admin_visible BOOLEAN NOT NULL DEFAULT true,
    admin_can_revise BOOLEAN NOT NULL DEFAULT false,
    customer_revision_required BOOLEAN NOT NULL DEFAULT false,
    is_sensitive_data BOOLEAN NOT NULL DEFAULT false,
    sensitivity_level VARCHAR(32) DEFAULT 'INTERNAL', -- INTERNAL, CONFIDENTIAL, RESTRICTED, PUBLIC
    field_config JSONB, -- JSON for UI-agnostic field configuration (e.g., validators, min/max)
    dependency_rules JSONB, -- JSON for show/hide logic
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    FOREIGN KEY (master_data_source_id) REFERENCES master_data_sources(id) ON DELETE SET NULL
);

-- Create indexes for field_masters table
CREATE INDEX IF NOT EXISTS idx_field_masters_product ON field_masters (product_id);
CREATE INDEX IF NOT EXISTS idx_field_masters_customer_step ON field_masters (product_id, customer_step_number, customer_display_order);
CREATE INDEX IF NOT EXISTS idx_field_masters_admin_step ON field_masters (product_id, admin_step_number, admin_display_order);
CREATE INDEX IF NOT EXISTS idx_field_masters_field_name ON field_masters (field_name);
CREATE INDEX IF NOT EXISTS idx_field_masters_customer_visible ON field_masters (customer_visible);
CREATE INDEX IF NOT EXISTS idx_field_masters_admin_visible ON field_masters (admin_visible);

-- Applications table
CREATE TABLE IF NOT EXISTS applications (
    id VARCHAR(64) PRIMARY KEY,
    product_id VARCHAR(64) NOT NULL,
    application_number VARCHAR(64) NOT NULL UNIQUE,
    applicant_id VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT', -- DRAFT, SUBMITTED, ADMIN_REVIEW, SUPERVISOR_REVIEW, APPROVED, REJECTED, REVISION_REQUIRED
    review_level VARCHAR(32) DEFAULT 'NONE', -- NONE, ADMIN, SUPERVISOR, COMPLETED
    current_reviewer_id VARCHAR(64),
    current_reviewer_role VARCHAR(32), -- ADMIN, SUPERVISOR, MANAGER
    submitted_at TIMESTAMPTZ,
    admin_review_started_at TIMESTAMPTZ,
    supervisor_review_started_at TIMESTAMPTZ,
    approved_at TIMESTAMPTZ,
    rejected_at TIMESTAMPTZ,
    priority VARCHAR(16) NOT NULL DEFAULT 'NORMAL', -- LOW, NORMAL, HIGH, URGENT
    sla_deadline TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Create indexes for applications table
CREATE INDEX IF NOT EXISTS idx_applications_product ON applications (product_id);
CREATE INDEX IF NOT EXISTS idx_applications_applicant ON applications (applicant_id);
CREATE INDEX IF NOT EXISTS idx_applications_status ON applications (status);
CREATE INDEX IF NOT EXISTS idx_applications_reviewer ON applications (current_reviewer_id, current_reviewer_role);
CREATE INDEX IF NOT EXISTS idx_applications_priority ON applications (priority);
CREATE INDEX IF NOT EXISTS idx_applications_review_level ON applications (review_level);
CREATE INDEX IF NOT EXISTS idx_applications_sla ON applications (sla_deadline) WHERE sla_deadline IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_applications_submitted ON applications (submitted_at) WHERE submitted_at IS NOT NULL;

-- Application Field Data - Store actual field values with approval status
CREATE TABLE IF NOT EXISTS application_field_data (
    id VARCHAR(64) PRIMARY KEY,
    application_id VARCHAR(64) NOT NULL,
    field_master_id VARCHAR(64) NOT NULL,
    field_value TEXT,
    original_value TEXT, -- Customer's original input
    admin_revised_value TEXT, -- Admin-corrected value
    is_hidden BOOLEAN NOT NULL DEFAULT false,
    is_mandatory_override BOOLEAN, -- Override field-level mandatory setting
    is_disabled BOOLEAN NOT NULL DEFAULT false,
    field_status VARCHAR(32) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, REVISION_REQUIRED
    approval_level VARCHAR(32) DEFAULT 'NONE', -- NONE, ADMIN, SUPERVISOR
    validation_errors JSONB, -- JSON string for validation errors
    validation_passed BOOLEAN DEFAULT false,
    last_validated_at TIMESTAMPTZ,
    last_reviewed_by VARCHAR(64),
    last_reviewed_at TIMESTAMPTZ,
    reviewer_role VARCHAR(32), -- ADMIN, SUPERVISOR, MANAGER
    rejection_reason TEXT,
    revision_instructions TEXT,
    admin_edited BOOLEAN NOT NULL DEFAULT false,
    admin_edit_reason TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    FOREIGN KEY (field_master_id) REFERENCES field_masters(id) ON DELETE CASCADE,
    UNIQUE(application_id, field_master_id)
);

-- Create indexes for application_field_data table
CREATE INDEX IF NOT EXISTS idx_application_field_data_application ON application_field_data (application_id);
CREATE INDEX IF NOT EXISTS idx_application_field_data_field_master ON application_field_data (field_master_id);
CREATE INDEX IF NOT EXISTS idx_application_field_data_status ON application_field_data (field_status);
CREATE INDEX IF NOT EXISTS idx_application_field_data_approval ON application_field_data (approval_level);
CREATE INDEX IF NOT EXISTS idx_application_field_data_reviewer ON application_field_data (last_reviewed_by, reviewer_role);
CREATE INDEX IF NOT EXISTS idx_application_field_data_validation ON application_field_data (validation_passed) WHERE validation_passed IS NOT NULL;