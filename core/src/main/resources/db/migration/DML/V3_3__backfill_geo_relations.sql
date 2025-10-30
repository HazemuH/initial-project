-- V9_1 - Backfill parent-code relations for GEO masters (UTC)
-- Populate the new relation columns from existing hierarchical codes
-- Idempotent: only sets when target column is NULL
SET timezone = 'UTC';

-- master_cities.province_code from e.g. ID-JK-1 -> ID-JK
UPDATE master_cities
SET province_code = regexp_replace(code, '^([A-Z]{2}-[A-Z]{2}).*$', '\1')
WHERE province_code IS NULL;

-- master_districts.city_code from e.g. ID-JK-1-2 -> ID-JK-1
UPDATE master_districts
SET city_code = regexp_replace(code, '^([A-Z]{2}-[A-Z]{2}-[0-9]+).*$','\1')
WHERE city_code IS NULL;

-- master_villages.district_code from e.g. ID-JK-1-1-2 -> ID-JK-1-1
UPDATE master_villages
SET district_code = regexp_replace(code, '^([A-Z]{2}-[A-Z]{2}-[0-9]+-[0-9]+).*$','\1')
WHERE district_code IS NULL;

-- Note: master_zips.district_code requires mapping not derivable from zip code alone; left NULL intentionally


