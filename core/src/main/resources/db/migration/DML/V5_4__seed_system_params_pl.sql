-- V1_4 DML - System Params (PL web + schedulers)

INSERT INTO system_param (id, group_key, param_key, param_value, description, is_active, updated_by, created_at, updated_at)
VALUES ('a6e6b3c4-1b6c-46f1-8fd5-2f5a9c6f0f11', 'system.web', 'presign-base-url', 'https://object-store/presign/', 'Base URL for presign generation', TRUE, 'flyway', NOW() AT TIME ZONE 'UTC', NOW() AT TIME ZONE 'UTC')
ON CONFLICT (group_key, param_key) DO NOTHING;

INSERT INTO system_param (id, group_key, param_key, param_value, description, is_active, updated_by, created_at, updated_at)
VALUES ('d3a0f2d8-7b0c-41f8-8c5e-9b1ac2d3f022', 'system.web', 'presign-ttl', '300', 'Presign URL TTL seconds', TRUE, 'flyway', NOW() AT TIME ZONE 'UTC', NOW() AT TIME ZONE 'UTC')
ON CONFLICT (group_key, param_key) DO NOTHING;

INSERT INTO system_param (id, group_key, param_key, param_value, description, is_active, updated_by, created_at, updated_at)
VALUES ('f8a4c7b2-9d1e-4e63-9a27-3d1b7a2f7b33', 'system.schedulers', 'cardworks-export-cron', '0 15 1 * * *', 'Daily CardWorks export cron', TRUE, 'flyway', NOW() AT TIME ZONE 'UTC', NOW() AT TIME ZONE 'UTC')
ON CONFLICT (group_key, param_key) DO NOTHING;

INSERT INTO system_param (id, group_key, param_key, param_value, description, is_active, updated_by, created_at, updated_at)
VALUES ('b1c5d9e0-2f3a-4b6c-8d7e-1a2b3c4d5e44', 'system.schedulers', 'cardworks-import-cron', '0 45 1 * * *', 'Daily CardWorks import cron', TRUE, 'flyway', NOW() AT TIME ZONE 'UTC', NOW() AT TIME ZONE 'UTC')
ON CONFLICT (group_key, param_key) DO NOTHING;


