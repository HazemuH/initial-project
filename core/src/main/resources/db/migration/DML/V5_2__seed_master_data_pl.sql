-- V1_2 DML - Master Data sources (PL)

INSERT INTO master_data_sources (id, source_name, source_description, endpoint_url, endpoint_method, response_mapping, cache_enabled, cache_duration_minutes, is_active, fallback_data, created_by)
VALUES ('6d9d2f9b-2b7a-4c1f-9d13-1f7a0d6c3a01', 'loan_purposes', 'Loan Purpose Options', '/api/v1/master/loan-purposes', 'GET', '{"data_path":"data","value_field":"code","label_field":"name"}', true, 60, true, '[{"value":"PERSONAL","label":"Personal Use"},{"value":"BUSINESS","label":"Business"},{"value":"EDUCATION","label":"Education"}]', 'flyway')
ON CONFLICT (source_name) DO NOTHING;

INSERT INTO master_data_sources (id, source_name, source_description, endpoint_url, endpoint_method, response_mapping, cache_enabled, cache_duration_minutes, is_active, fallback_data, created_by)
VALUES ('9a1b3c5d-7e9f-4a1b-8c2d-3e4f5a6b7c02', 'employment_types', 'Employment Type Options', '/api/v1/master/employment-types', 'GET', '{"data_path":"data","value_field":"code","label_field":"name"}', true, 60, true, '[{"value":"EMPLOYED","label":"Employed"},{"value":"SELF_EMPLOYED","label":"Self Employed"},{"value":"UNEMPLOYED","label":"Unemployed"}]', 'flyway')
ON CONFLICT (source_name) DO NOTHING;

INSERT INTO master_data_sources (id, source_name, source_description, endpoint_url, endpoint_method, response_mapping, cache_enabled, cache_duration_minutes, is_active, fallback_data, created_by)
VALUES ('3e5f7a9b-1c2d-4e5f-8a9b-0c1d2e3f4a03', 'banks', 'Bank Options', '/api/v1/master/banks', 'GET', '{"data_path":"data","value_field":"code","label_field":"name"}', true, 60, true, '[{"value":"BCA","label":"Bank Central Asia"},{"value":"BNI","label":"Bank Negara Indonesia"},{"value":"BRI","label":"Bank Rakyat Indonesia"}]', 'flyway')
ON CONFLICT (source_name) DO NOTHING;

-- Branches master (for screening/preference)
INSERT INTO master_data_sources (id, source_name, source_description, endpoint_url, endpoint_method, response_mapping, cache_enabled, cache_duration_minutes, is_active, fallback_data, created_by)
VALUES ('7c8d9e0f-1a2b-3c4d-5e6f-7a8b9c0d1e04', 'branches', 'Nearest Branch Options', '/api/v1/master/branches', 'GET', '{"data_path":"data","value_field":"code","label_field":"name"}', true, 60, true, '[{"value":"HQ","label":"Kantor Pusat Mayapada"},{"value":"SMB","label":"Kantor Capem Salemba"},{"value":"BDU","label":"Kantor Cabang Bandengan Utara"}]', 'flyway')
ON CONFLICT (source_name) DO NOTHING;


