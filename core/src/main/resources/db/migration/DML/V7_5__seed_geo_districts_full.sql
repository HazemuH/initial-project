-- V7_5 - Seed GEO Districts (Kecamatan) (Indonesia, partial start) (UTC)
SET timezone = 'UTC';

-- Jakarta Selatan (ID-JK-1)
insert into master_districts(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-1-1', 'Kebayoran Baru', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_districts(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-1-2', 'Kebayoran Lama', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Jakarta Timur (ID-JK-2)
insert into master_districts(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-2-1', 'Matraman', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_districts(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-2-2', 'Jatinegara', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


