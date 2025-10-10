-- V7_3 - Seed GEO Provinces (Indonesia, full) (UTC)
-- Note: Uses ISO-like province codes where applicable; names follow official Indonesian naming.
SET timezone = 'UTC';

-- Provinces (38 as of current administrative divisions)
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-AC', 'Aceh', 1, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-SU', 'Sumatera Utara', 2, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-SB', 'Sumatera Barat', 3, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-RI', 'Riau', 4, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-JA', 'Jambi', 5, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-SS', 'Sumatera Selatan', 6, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-BE', 'Bengkulu', 7, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-LA', 'Lampung', 8, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-BB', 'Kepulauan Bangka Belitung', 9, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-KR', 'Kepulauan Riau', 10, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-JK', 'DKI Jakarta', 11, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-JB', 'Jawa Barat', 12, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-JT', 'Jawa Tengah', 13, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-YO', 'DI Yogyakarta', 14, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-JI', 'Jawa Timur', 15, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-BT', 'Banten', 16, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-BA', 'Bali', 17, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-NB', 'Nusa Tenggara Barat', 18, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-NT', 'Nusa Tenggara Timur', 19, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-KB', 'Kalimantan Barat', 20, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-KT', 'Kalimantan Tengah', 21, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-KS', 'Kalimantan Selatan', 22, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-KI', 'Kalimantan Timur', 23, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-KU', 'Kalimantan Utara', 24, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-SA', 'Sulawesi Utara', 25, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-ST', 'Sulawesi Tengah', 26, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-SG', 'Sulawesi Tenggara', 27, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-SN', 'Sulawesi Selatan', 28, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-SR', 'Sulawesi Barat', 29, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-GO', 'Gorontalo', 30, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-MA', 'Maluku', 31, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-MU', 'Maluku Utara', 32, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-PB', 'Papua Barat', 33, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-PT', 'Papua Barat Daya', 34, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-PA', 'Papua', 35, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-PE', 'Papua Pegunungan', 36, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-PS', 'Papua Selatan', 37, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;
insert into master_provinces(id, code, name, sequence, created_at, created_by, updated_at, updated_by) values
 (gen_random_uuid()::text, 'ID-PD', 'Papua Tengah', 38, (current_timestamp at time zone 'UTC'), 'system', (current_timestamp at time zone 'UTC'), 'system') on conflict (code) do nothing;


