-- V7_7 - Seed GEO Postal Codes (Indonesia, partial start) (UTC)
SET timezone = 'UTC';

-- Kebayoran Baru area
insert into master_zips(id, code, name, covered, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, '12110', 'Kebayoran Baru', true, 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_zips(id, code, name, covered, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, '12120', 'Kebayoran Baru', true, 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Matraman area
insert into master_zips(id, code, name, covered, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, '13110', 'Matraman', true, 3, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_zips(id, code, name, covered, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, '13120', 'Utan Kayu', true, 4, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


