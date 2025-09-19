-- Align IDs and foreign keys to varchar(36) to match BaseEntity

alter table if exists form_schemas alter column id type varchar(36) using id::text;

alter table if exists form_steps alter column id type varchar(36) using id::text;
alter table if exists form_steps alter column schema_id type varchar(36) using schema_id::text;

alter table if exists form_fields alter column id type varchar(36) using id::text;
alter table if exists form_fields alter column schema_id type varchar(36) using schema_id::text;
alter table if exists form_fields alter column step_id type varchar(36) using step_id::text;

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

alter table if exists customer_applications alter column id type varchar(36) using id::text;

alter table if exists application_timeline alter column id type varchar(36) using id::text;
alter table if exists application_timeline alter column application_id type varchar(36) using application_id::text;

alter table if exists revision_requests alter column id type varchar(36) using id::text;
alter table if exists revision_requests alter column application_id type varchar(36) using application_id::text;

alter table if exists revision_items alter column id type varchar(36) using id::text;
alter table if exists revision_items alter column revision_id type varchar(36) using revision_id::text;


