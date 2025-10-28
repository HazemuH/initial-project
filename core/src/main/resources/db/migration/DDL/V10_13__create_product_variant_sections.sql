-- V10_13 - Product Variant Sections (Benefits, Cashback, Fees, Terms)
-- All timestamps are UTC+0
SET timezone = 'UTC';

-- Benefits: ordered list with optional logo and title
CREATE TABLE IF NOT EXISTS product_variant_benefits (
    id VARCHAR(64) PRIMARY KEY,
    variant_id VARCHAR(64) NOT NULL,
    sequence INTEGER NOT NULL DEFAULT 0,
    logo_file_id VARCHAR(128),
    title VARCHAR(200),
    description_html TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    CONSTRAINT fk_benefit_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_benefit_variant_sequence
    ON product_variant_benefits (variant_id, sequence);

-- Cashback items: ordered list with optional logo and title
CREATE TABLE IF NOT EXISTS product_variant_cashbacks (
    id VARCHAR(64) PRIMARY KEY,
    variant_id VARCHAR(64) NOT NULL,
    sequence INTEGER NOT NULL DEFAULT 0,
    logo_file_id VARCHAR(128),
    title VARCHAR(200),
    description_html TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    CONSTRAINT fk_cashback_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_cashback_variant_sequence
    ON product_variant_cashbacks (variant_id, sequence);

-- Cashback explanations/notes for the whole cashback section (ordered text blocks)
CREATE TABLE IF NOT EXISTS product_variant_cashback_notes (
    id VARCHAR(64) PRIMARY KEY,
    variant_id VARCHAR(64) NOT NULL,
    sequence INTEGER NOT NULL DEFAULT 0,
    text_html TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    CONSTRAINT fk_cashback_note_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_cashback_note_variant_sequence
    ON product_variant_cashback_notes (variant_id, sequence);

-- Annual fee: header + per-year details (wizard)
CREATE TABLE IF NOT EXISTS product_variant_fees (
    id VARCHAR(64) PRIMARY KEY,
    variant_id VARCHAR(64) NOT NULL,
    wizard_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    total_years INTEGER,
    logo_file_id VARCHAR(128),
    title VARCHAR(200),
    description_html TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    CONSTRAINT fk_fee_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_fee_variant ON product_variant_fees (variant_id);

CREATE TABLE IF NOT EXISTS product_variant_fee_details (
    id VARCHAR(64) PRIMARY KEY,
    fee_id VARCHAR(64) NOT NULL,
    year_number INTEGER NOT NULL,
    amount NUMERIC(18,2),
    note_html TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    CONSTRAINT fk_fee_detail_fee FOREIGN KEY (fee_id) REFERENCES product_variant_fees(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_fee_detail_year
    ON product_variant_fee_details (fee_id, year_number);

-- Variant-level T&Cs
CREATE TABLE IF NOT EXISTS product_variant_terms (
    id VARCHAR(64) PRIMARY KEY,
    variant_id VARCHAR(64) NOT NULL UNIQUE,
    tnc_general_html TEXT,
    tnc_document_requirements_html TEXT,
    created_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    created_by VARCHAR(64),
    updated_at TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_by VARCHAR(64),
    CONSTRAINT fk_terms_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id) ON DELETE CASCADE
);


