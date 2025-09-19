-- Add audit columns to match BaseEntity (created_at/by, updated_at/by)

do $$ begin
  -- helper function not needed; use simple alter with IF NOT EXISTS
  null;
end $$;

-- function to reduce duplication is not available in plain SQL migration; list tables explicitly

alter table if exists form_schemas add column if not exists created_at timestamptz default now();
alter table if exists form_schemas add column if not exists created_by varchar(255);
alter table if exists form_schemas add column if not exists updated_at timestamptz;
alter table if exists form_schemas add column if not exists updated_by varchar(255);

alter table if exists form_steps add column if not exists created_at timestamptz default now();
alter table if exists form_steps add column if not exists created_by varchar(255);
alter table if exists form_steps add column if not exists updated_at timestamptz;
alter table if not exists form_steps add column if not exists updated_by varchar(255);

alter table if exists form_fields add column if not exists created_at timestamptz default now();
alter table if exists form_fields add column if not exists created_by varchar(255);
alter table if exists form_fields add column if not exists updated_at timestamptz;
alter table if exists form_fields add column if not exists updated_by varchar(255);

alter table if exists field_validations add column if not exists created_at timestamptz default now();
alter table if exists field_validations add column if not exists created_by varchar(255);
alter table if exists field_validations add column if not exists updated_at timestamptz;
alter table if exists field_validations add column if not exists updated_by varchar(255);

alter table if exists field_options add column if not exists created_at timestamptz default now();
alter table if exists field_options add column if not exists created_by varchar(255);
alter table if exists field_options add column if not exists updated_at timestamptz;
alter table if exists field_options add column if not exists updated_by varchar(255);

alter table if exists field_option_providers add column if not exists created_at timestamptz default now();
alter table if exists field_option_providers add column if not exists created_by varchar(255);
alter table if exists field_option_providers add column if not exists updated_at timestamptz;
alter table if exists field_option_providers add column if not exists updated_by varchar(255);

alter table if exists field_file_constraints add column if not exists created_at timestamptz default now();
alter table if exists field_file_constraints add column if not exists created_by varchar(255);
alter table if exists field_file_constraints add column if not exists updated_at timestamptz;
alter table if exists field_file_constraints add column if not exists updated_by varchar(255);

alter table if exists field_visibility_rules add column if not exists created_at timestamptz default now();
alter table if exists field_visibility_rules add column if not exists created_by varchar(255);
alter table if exists field_visibility_rules add column if not exists updated_at timestamptz;
alter table if exists field_visibility_rules add column if not exists updated_by varchar(255);

alter table if exists customer_applications add column if not exists created_at timestamptz default now();
alter table if exists customer_applications add column if not exists created_by varchar(255);
alter table if exists customer_applications add column if not exists updated_by varchar(255);

alter table if exists application_timeline add column if not exists created_at timestamptz default now();
alter table if exists application_timeline add column if not exists created_by varchar(255);
alter table if exists application_timeline add column if not exists updated_at timestamptz;
alter table if exists application_timeline add column if not exists updated_by varchar(255);

alter table if exists revision_requests add column if not exists created_at timestamptz default now();
alter table if exists revision_requests add column if not exists created_by varchar(255);
alter table if exists revision_requests add column if not exists updated_at timestamptz;
alter table if exists revision_requests add column if not exists updated_by varchar(255);

alter table if exists revision_items add column if not exists created_at timestamptz default now();
alter table if exists revision_items add column if not exists created_by varchar(255);
alter table if exists revision_items add column if not exists updated_at timestamptz;
alter table if exists revision_items add column if not exists updated_by varchar(255);


