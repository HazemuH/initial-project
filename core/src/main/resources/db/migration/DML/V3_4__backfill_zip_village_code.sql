-- V9_3 - Backfill village_code for master_zips (UTC)
-- If we can infer village from area name patterns, otherwise leave NULL
SET timezone = 'UTC';

-- Example heuristic mapping (SAFE NO-OP if not matched). Adjust when official mapping is available.
UPDATE master_zips z
SET village_code = v.code
FROM master_villages v
WHERE z.village_code IS NULL
  AND z.name = v.name;

-- Note: Full mapping may require a curated dataset; rows not matched remain NULL by design


