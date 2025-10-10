-- Create table for storing public microsite bootstrap templates (PL/CC)
-- One active template per category at a time; supports versioning and rollback
--
-- Rationale:
-- - Keep rich UI schema (widgets, rules, binds) in JSONB for agility
-- - DB-first so Ops can manage versions without code deploy
-- - Fallback to resource file if DB is empty

SET timezone = 'UTC';

create table if not exists form_bootstrap_templates (
    id varchar(36) primary key,
    category_code varchar(32) not null,
    version varchar(64) not null,
    active boolean not null default true,
    template_json jsonb not null,
    created_at timestamptz default (current_timestamp at time zone 'UTC'),
    created_by varchar(64) default 'flyway',
    updated_at timestamptz default (current_timestamp at time zone 'UTC'),
    updated_by varchar(64) default 'flyway'
);

create index if not exists idx_fbt_category on form_bootstrap_templates(category_code);
create index if not exists idx_fbt_category_active on form_bootstrap_templates(category_code, active);


