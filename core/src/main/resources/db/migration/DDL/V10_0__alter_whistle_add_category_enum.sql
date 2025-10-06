-- Convert existing category labels to enum name in the same column (single column approach)
SET timezone = 'UTC';

UPDATE whistle_reports
SET category = CASE
  WHEN category ILIKE 'Fraud' THEN 'FRAUD'
  WHEN category ILIKE 'Pelanggaran Kode Etik' THEN 'PELANGGARAN_KODE_ETIK'
  WHEN category ILIKE 'Benturan Kepentingan' THEN 'BENTURAN_KEPENTINGAN'
  WHEN category ILIKE 'Pelanggaran Hukum' THEN 'PELANGGARAN_HUKUM'
  WHEN category ILIKE 'Lainnya' THEN 'LAINNYA'
  ELSE category
END;


