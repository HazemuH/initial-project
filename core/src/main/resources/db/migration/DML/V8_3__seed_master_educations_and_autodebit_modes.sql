-- Seed minimal data for educations and autodebit modes
SET timezone = 'UTC';

-- Educations
insert into master_educations(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'SD', 'SD/Sederajat', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_educations(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'SMP', 'SMP/Sederajat', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_educations(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'SMA', 'SMA/Sederajat', 3, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_educations(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'DIP', 'Diploma', 4, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_educations(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'S1', 'Sarjana (S1)', 5, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_educations(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'S2', 'Magister (S2)', 6, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Autodebit Modes
insert into master_autodebit_modes(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'NONE', 'Tidak Ada', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_autodebit_modes(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'MINIMUM', 'Minimum Payment', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_autodebit_modes(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'FULL', 'Full Payment', 3, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


