-- Form schema (normalized tables) per category/variant
create table if not exists form_schemas (
    id varchar(36) primary key,
    category_code varchar(32) not null,
    variant_code varchar(64),
    version varchar(64) not null,
    config_version varchar(64) not null,
    active boolean not null default true,
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_form_schema_category on form_schemas(category_code, active);

create table if not exists form_steps (
    id varchar(36) primary key,
    schema_id varchar(36) not null references form_schemas(id) on delete cascade,
    key varchar(64) not null,
    title varchar(128) not null,
    step_order int not null,
    unique(schema_id, key),
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_form_steps_schema on form_steps(schema_id, step_order);

create table if not exists form_fields (
    id varchar(36) primary key,
    schema_id varchar(36) not null references form_schemas(id) on delete cascade,
    step_id varchar(36) not null references form_steps(id) on delete cascade,
    key varchar(256) not null,
    label varchar(256) not null,
    type varchar(32) not null,
    required boolean not null default false,
    field_order int not null default 0,
    admin_editable boolean not null default false,
    revisable_by_customer boolean not null default true,
    sensitive boolean not null default false,
    mask varchar(16),
    default_value varchar(512),
    widget varchar(32),
    placeholder varchar(256),
    unique(schema_id, key),
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_form_fields_step on form_fields(step_id, field_order);

create table if not exists field_validations (
    id varchar(36) primary key,
    field_id varchar(36) not null references form_fields(id) on delete cascade,
    min_numeric numeric(18,2),
    max_numeric numeric(18,2),
    min_length int,
    max_length int,
    regex varchar(256),
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_field_validations_field on field_validations(field_id);

create table if not exists field_options (
    id varchar(36) primary key,
    field_id varchar(36) not null references form_fields(id) on delete cascade,
    value varchar(256) not null,
    label varchar(256) not null,
    option_order int not null default 0,
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_field_options_field on field_options(field_id, option_order);

create table if not exists field_option_providers (
    id varchar(36) primary key,
    field_id varchar(36) not null references form_fields(id) on delete cascade,
    url varchar(512) not null,
    query_param varchar(64),
    min_chars int,
    debounce_ms int,
    cache_ttl_sec int,
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_field_opt_prov_field on field_option_providers(field_id);

create table if not exists field_file_constraints (
    id varchar(36) primary key,
    field_id varchar(36) not null references form_fields(id) on delete cascade,
    doc_type varchar(64) not null,
    max_size_mb int,
    min_width int,
    min_height int,
    blur_score_min numeric(3,2),
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_field_file_constraints_field on field_file_constraints(field_id);

create table if not exists field_visibility_rules (
    id varchar(36) primary key,
    field_id varchar(36) not null references form_fields(id) on delete cascade,
    when_field varchar(256) not null,
    op varchar(8) not null,
    value varchar(256),
    group_key varchar(64),
    logic varchar(8) not null default 'AND',
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_field_visibility_field on field_visibility_rules(field_id);

-- Customer applications (payload stored as JSON for flexibility)
create table if not exists customer_applications (
    id varchar(36) primary key,
    application_no varchar(64) not null unique,
    category_code varchar(32) not null,
    status varchar(32) not null,
    payload_json text not null,
    submitted_at timestamptz not null default (current_timestamp at time zone 'UTC'),
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_cust_app_cat_status on customer_applications(category_code, status);

-- Timeline per application
create table if not exists application_timeline (
    id varchar(36) primary key,
    application_id varchar(36) not null references customer_applications(id) on delete cascade,
    step_key varchar(64) not null,
    status varchar(32) not null,
    message varchar(1024),
    checked_at timestamptz,
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_app_timeline_app on application_timeline(application_id);

-- Revision requests
create table if not exists revision_requests (
    id varchar(36) primary key,
    application_id varchar(36) not null references customer_applications(id) on delete cascade,
    due_date timestamptz not null,
    status varchar(32) not null,
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_revision_app on revision_requests(application_id);

-- Revision items
create table if not exists revision_items (
    id varchar(36) primary key,
    revision_id varchar(36) not null references revision_requests(id) on delete cascade,
    kind varchar(8) not null, -- FIELD|DOC
    item_key varchar(256) not null,
    reason varchar(512),
    required boolean not null default true,
    status varchar(32) not null default 'PENDING',
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64),
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64)
);
create index if not exists idx_revision_items_rev on revision_items(revision_id);


