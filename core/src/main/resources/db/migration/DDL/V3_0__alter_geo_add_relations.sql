-- V9_0 - Add parent-code relations for GEO masters (UTC)
-- Rationale: enable cascading filters Province -> City -> District -> Village -> Zip
SET timezone = 'UTC';

-- master_cities.province_code
ALTER TABLE IF EXISTS master_cities
    ADD COLUMN IF NOT EXISTS province_code VARCHAR(64);
CREATE INDEX IF NOT EXISTS idx_master_cities_province_code ON master_cities(province_code);
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_master_cities_province_code'
    ) THEN
        ALTER TABLE master_cities
            ADD CONSTRAINT fk_master_cities_province_code
            FOREIGN KEY (province_code) REFERENCES master_provinces(code);
    END IF;
END $$;

-- master_districts.city_code
ALTER TABLE IF EXISTS master_districts
    ADD COLUMN IF NOT EXISTS city_code VARCHAR(64);
CREATE INDEX IF NOT EXISTS idx_master_districts_city_code ON master_districts(city_code);
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_master_districts_city_code'
    ) THEN
        ALTER TABLE master_districts
            ADD CONSTRAINT fk_master_districts_city_code
            FOREIGN KEY (city_code) REFERENCES master_cities(code);
    END IF;
END $$;

-- master_villages.district_code
ALTER TABLE IF EXISTS master_villages
    ADD COLUMN IF NOT EXISTS district_code VARCHAR(64);
CREATE INDEX IF NOT EXISTS idx_master_villages_district_code ON master_villages(district_code);
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_master_villages_district_code'
    ) THEN
        ALTER TABLE master_villages
            ADD CONSTRAINT fk_master_villages_district_code
            FOREIGN KEY (district_code) REFERENCES master_districts(code);
    END IF;
END $$;

-- master_zips.district_code (optional mapping; may remain NULL until data is available)
ALTER TABLE IF EXISTS master_zips
    ADD COLUMN IF NOT EXISTS district_code VARCHAR(64);
CREATE INDEX IF NOT EXISTS idx_master_zips_district_code ON master_zips(district_code);
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_master_zips_district_code'
    ) THEN
        ALTER TABLE master_zips
            ADD CONSTRAINT fk_master_zips_district_code
            FOREIGN KEY (district_code) REFERENCES master_districts(code);
    END IF;
END $$;


