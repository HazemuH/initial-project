-- V7_6 - Seed GEO Villages (Kelurahan/Desa) (Indonesia, partial start) (UTC)
SET timezone = 'UTC';

-- Kebayoran Baru (ID-JK-1-1)
insert into master_villages(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-1-1-1', 'Selong', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_villages(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-1-1-2', 'Gunung', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;

-- Matraman (ID-JK-2-1)
insert into master_villages(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-2-1-1', 'Utan Kayu Selatan', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_villages(id, code, name, sequence, created_at, created_by, updated_at, updated_by)
values (gen_random_uuid()::text, 'ID-JK-2-1-2', 'Utan Kayu Utara', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


