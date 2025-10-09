-- Purpose: Seed re-apply cooldown parameters for local dedup logic
-- - 7 days for system/bot rejection
-- - 6 months (~180 days) for analyst rejection (post CardWorks process)

SET timezone = 'UTC';

INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'reapply.cooldown.days.system-reject', 'NUMBER', '7', 'Cooldown days before re-apply if rejected by system/bot', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'reapply.cooldown.days.analyst-reject', 'NUMBER', '180', 'Cooldown days before re-apply if rejected by analyst', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;


