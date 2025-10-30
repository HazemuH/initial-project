-- V7_4 - Seed GEO Regencies/Cities (Indonesia, partial start) (UTC)
SET timezone = 'UTC';

-- DKI Jakarta (ID-JK)
insert into master_cities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-1', 'Jakarta Selatan', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_cities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-2', 'Jakarta Timur', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_cities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-3', 'Jakarta Pusat', 3, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_cities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-4', 'Jakarta Barat', 4, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_cities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-5', 'Jakarta Utara', 5, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Kabupaten Administrasi Kepulauan Seribu
insert into master_cities(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-6', 'Kepulauan Seribu', 6, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


