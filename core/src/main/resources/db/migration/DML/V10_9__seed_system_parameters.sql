-- Purpose: Seed initial system parameters used by current API
-- Notes:
-- - Non-secret values only
-- - Idempotent via ON CONFLICT(param_key) DO UPDATE/NOTHING
-- - UTC timestamps; created_by/updated_by = 'flyway'

SET timezone = 'UTC';

-- JWT / Auth
INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'security.jwt.access-ttl', 'NUMBER', '900', 'Access token TTL (seconds)', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'security.jwt.refresh-ttl', 'NUMBER', '1209600', 'Refresh token TTL (seconds, 14 days)', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

-- Rate limit (generic)
INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'ratelimit.user.requests-per-minute', 'NUMBER', '60', 'Default RPS per user per minute', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'ratelimit.admin.requests-per-minute', 'NUMBER', '30', 'Default RPS for admin per minute', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

-- Upload limits
INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'upload.max-size-mb.ktp', 'NUMBER', '5', 'Max size KTP (MB)', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'upload.max-size-mb.selfie', 'NUMBER', '5', 'Max size selfie (MB)', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

-- Revision SLA (align with application.yml defaults)
INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'revision.sla-days.pl', 'NUMBER', '7', 'PL revision SLA (days)', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'revision.sla-days.cc', 'NUMBER', '7', 'CC revision SLA (days)', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;

-- Maintenance toggle (default off)
INSERT INTO system_parameters (id, param_key, type, value, description, active, created_at, created_by, updated_at, updated_by)
VALUES (gen_random_uuid()::text, 'maintenance.readonly-mode.enabled', 'BOOLEAN', 'false', 'Global readonly toggle', true,
        (current_timestamp at time zone 'UTC'), 'flyway', (current_timestamp at time zone 'UTC'), 'flyway')
ON CONFLICT (param_key) DO NOTHING;


