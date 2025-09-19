-- Align IDs and foreign keys to varchar(36) to match BaseEntity

-- Drop foreign keys first
alter table if exists form_steps drop constraint if exists form_steps_schema_id_fkey;
alter table if exists form_fields drop constraint if exists form_fields_schema_id_fkey;
alter table if exists form_fields drop constraint if exists form_fields_step_id_fkey;
alter table if exists field_validations drop constraint if exists field_validations_field_id_fkey;
alter table if exists field_options drop constraint if exists field_options_field_id_fkey;
alter table if exists field_option_providers drop constraint if exists field_option_providers_field_id_fkey;
alter table if exists field_file_constraints drop constraint if exists field_file_constraints_field_id_fkey;
alter table if exists field_visibility_rules drop constraint if exists field_visibility_rules_field_id_fkey;
alter table if exists application_timeline drop constraint if exists application_timeline_application_id_fkey;
alter table if exists revision_requests drop constraint if exists revision_requests_application_id_fkey;
alter table if exists revision_items drop constraint if exists revision_items_revision_id_fkey;

-- Parent first
alter table if exists form_schemas alter column id type varchar(36) using id::text;

-- Steps
alter table if exists form_steps alter column id type varchar(36) using id::text;
alter table if exists form_steps alter column schema_id type varchar(36) using schema_id::text;

-- Fields
alter table if exists form_fields alter column id type varchar(36) using id::text;
alter table if exists form_fields alter column schema_id type varchar(36) using schema_id::text;
alter table if exists form_fields alter column step_id type varchar(36) using step_id::text;

-- Ancillary field tables
alter table if exists field_validations alter column id type varchar(36) using id::text;
alter table if exists field_validations alter column field_id type varchar(36) using field_id::text;

alter table if exists field_options alter column id type varchar(36) using id::text;
alter table if exists field_options alter column field_id type varchar(36) using field_id::text;

alter table if exists field_option_providers alter column id type varchar(36) using id::text;
alter table if exists field_option_providers alter column field_id type varchar(36) using field_id::text;

alter table if exists field_file_constraints alter column id type varchar(36) using id::text;
alter table if exists field_file_constraints alter column field_id type varchar(36) using field_id::text;

alter table if exists field_visibility_rules alter column id type varchar(36) using id::text;
alter table if exists field_visibility_rules alter column field_id type varchar(36) using field_id::text;

-- Applications
alter table if exists customer_applications alter column id type varchar(36) using id::text;

alter table if exists application_timeline alter column id type varchar(36) using id::text;
alter table if exists application_timeline alter column application_id type varchar(36) using application_id::text;

alter table if exists revision_requests alter column id type varchar(36) using id::text;
alter table if exists revision_requests alter column application_id type varchar(36) using application_id::text;

alter table if exists revision_items alter column id type varchar(36) using id::text;
alter table if exists revision_items alter column revision_id type varchar(36) using revision_id::text;

-- Recreate foreign keys
alter table if exists form_steps add constraint form_steps_schema_id_fkey foreign key (schema_id) references form_schemas(id) on delete cascade;
alter table if exists form_fields add constraint form_fields_schema_id_fkey foreign key (schema_id) references form_schemas(id) on delete cascade;
alter table if exists form_fields add constraint form_fields_step_id_fkey foreign key (step_id) references form_steps(id) on delete cascade;
alter table if exists field_validations add constraint field_validations_field_id_fkey foreign key (field_id) references form_fields(id) on delete cascade;
alter table if exists field_options add constraint field_options_field_id_fkey foreign key (field_id) references form_fields(id) on delete cascade;
alter table if exists field_option_providers add constraint field_option_providers_field_id_fkey foreign key (field_id) references form_fields(id) on delete cascade;
alter table if exists field_file_constraints add constraint field_file_constraints_field_id_fkey foreign key (field_id) references form_fields(id) on delete cascade;
alter table if exists field_visibility_rules add constraint field_visibility_rules_field_id_fkey foreign key (field_id) references form_fields(id) on delete cascade;
alter table if exists application_timeline add constraint application_timeline_application_id_fkey foreign key (application_id) references customer_applications(id) on delete cascade;
alter table if exists revision_requests add constraint revision_requests_application_id_fkey foreign key (application_id) references customer_applications(id) on delete cascade;
alter table if exists revision_items add constraint revision_items_revision_id_fkey foreign key (revision_id) references revision_requests(id) on delete cascade;


