-- Seed initial PL bootstrap template from current resource content
-- Idempotent upsert by (category_code, version)

SET timezone = 'UTC';

insert into form_bootstrap_templates(id, category_code, version, active, template_json, created_at, created_by, updated_at, updated_by)
values (
  gen_random_uuid()::text,
  'PL',
  '2025-09-24',
  true,
  '{}'::jsonb,
  (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway'
)
on conflict do nothing;


