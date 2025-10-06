## PL & CC Customer Web — End-to-End Plan (Bootstrap → Submit → Review → Revision → SLA)

### 1) Bootstrap & Configuration
- Source-of-truth: JSON template per kategori (PL/CC) disimpan di DB (table baru: `form_bootstrap_templates`), fallback ke resource file `core/src/main/resources/public-bootstrap/*.json`.
- Endpoint public: `GET /api/v1/public/{category}/bootstrap` (db-first, fallback file). Versi di template; boleh override tanggal (UTC) untuk cache-busting.

### 2) Submit Aplikasi (Customer)
- Endpoint public: `POST /api/v1/public/{category}/applications`.
- Request mengikuti struktur final PL JSON (grouped: documents, personal, employment, facility, disbursement, postFlow/consent). Dokumen diunggah via `POST /api/v1/public/{category}/files` → dapat `fileId` → direferensikan di submit.
- Persist ke DB:
  - `customer_applications`:
    - `application_no` (unik), `category_code` (PL/CC), `status` (awal: `IN_REVIEW`), `payload_json` (seluruh jawaban), `submitted_at` UTC, audit fields.
  - `application_timeline`: event `SUBMITTED` + info ringkas.

### 3) Review Admin (Back Office)
- Admin menampilkan ringkasan dari `payload_json` + dokumen (`fileId`/`docType`) + master labels (via service masters).
- Aksi Admin:
  - Approve / Reject aplikasi (ubah `customer_applications.status`, tambah timeline `APPROVED`/`REJECTED`).
  - Revisi granular per jawaban (field/dokumen) dengan alasan dan wajib/tidak.
  - Edit langsung “non-sensitive” fields di payload (opsional, bila kebijakan mengizinkan) → catat audit + timeline `ADMIN_EDITED`.

### 4) Revisi (Granular, Sensitive vs Non-sensitive)
- Model DB (sudah tersedia, dipakai penuh):
  - `revision_requests`: satu header per aplikasi, `due_date` (SLA), `status` = `OPEN`/`CLOSED`/`EXPIRED`.
  - `revision_items`: per item, `kind` = `FIELD`|`DOC`, `item_key` (harus match key di payload atau `bind.docType` dokumen), `reason`, `required`, `status` = `PENDING`/`ACCEPTED`/`REJECTED`.
- Endpoint public:
  - `GET /api/v1/public/{cat}/applications/{applicationNo}/revision` → daftar item + due date.
  - `POST /api/v1/public/{cat}/applications/{applicationNo}/revision` → submit perubahan parsial untuk item yang diminta.
- Persist revisi (service):
  - Update sebagian `payload_json` menggunakan `item_key` (JSON patch/merge dengan Jackson `ObjectNode`).
  - Set `revision_items.status` per item (ACCEPTED/REJECTED) sesuai validasi.
  - Tambah timeline `REVISION_SUBMITTED` / `REVISION_ACCEPTED` per batch.
  - Jika seluruh item sudah `ACCEPTED` → `revision_requests.status = CLOSED`, lanjutkan review/decision.
- Sensitive vs Non-sensitive:
  - Non-sensitive: Admin boleh edit langsung (opsional); tetap rekam audit + timeline.
  - Sensitive: Harus via mekanisme revisi ke customer (Admin tidak mengubah langsung). Penentuan sensitivitas via policy di service (dapat memanfaatkan `form_fields.sensitive` bila kita sinkronkan mapping, atau konfigurasi policy map di code/config).

### 5) SLA & Reminder
- Simpan `due_date` pada `revision_requests`.
- Scheduler/Job:
  - Kirim reminder H+N / H-1 sebelum due date (konfigurabel per produk).
  - Auto-expire saat lewat `due_date` dan masih ada `revision_items` berstatus `PENDING` → set `revision_requests.status=EXPIRED`, ubah `customer_applications.status` sesuai kebijakan (mis. `REJECTED`), tambah timeline `REVISION_EXPIRED`, kirim notifikasi email.

### 6) Masters & Coverage (Public)
- `GET /api/v1/public/{cat}/masters?keys=...` → master kecil (religions, educations, industries, banks, loan-tenors, marital-statuses, dll.) dengan TTL sesuai kebutuhan.
- `GET /api/v1/public/{cat}/coverage?postal=...` → validasi coverage kode pos.

### 7) Penyimpanan Template (DB-first)
- Tabel baru: `form_bootstrap_templates` (DDL baru via Flyway):
  - `id` (UUID), `category_code` (indexed), `version`, `active` (indexed), `template_json` (JSONB), audit fields (UTC), index tambahan bila perlu.
- DML seed: masukkan PL template saat ini (`pl.json`) sebagai versi awal `active=true`.
- Service bootstrap: ambil template aktif terbaru dari DB; fallback ke file bila kosong.

### 8) Validasi, Security & Observability
- Validasi input (format email/telepon/NIK/NPWP, batas angka nominal, dsb); sanitasi string; batasi ukuran/tipe file upload.
- Rate limiting pada public endpoints; AV/malware scanning untuk file (bisa stub/akan diintegrasi).
- Semua waktu UTC; audit log + correlationId; timeline lengkap; metrics (submit/revision/approval/reject), tracing untuk eksternal call.

### 9) Layer Baca untuk IT Ops (Opsional/Fase 2)
- Hybrid: `payload_json` tetap source-of-truth. Sediakan view/materialized view/tabel flat untuk pelaporan.
- Postgres JSONB generated columns + index pada field penting (loan amount, tenor, income, postal, bankCode, dll.).
- Alternatif: ETL (Airflow/Spring Batch) isi tabel flat untuk BI tanpa mengubah write-path.

### 10) Implementasi (Task List)
- Flyway DDL: `V7_0__create_form_bootstrap_templates.sql` (UTC, IF NOT EXISTS, index).
- Flyway DML: `V7_1__seed_pl_bootstrap_template.sql` (idempotent upsert).
- Entity & Repo: `FormBootstrapTemplate`, `FormBootstrapTemplateRepository`.
- Service:
  - `bootstrap()` DB-first fallback resource.
  - `submit()` simpan payload JSON lengkap, set status, timeline.
  - `status()` tarik status + timeline.
  - `getRevision()` kembalikan dueDate + items dari `revision_requests/items`.
  - `submitRevision()` patch JSON berdasarkan `item_key`, set status item, close request jika semua accepted.
- Admin API (fase selanjutnya): approve/reject, create revision request + items, edit non-sensitive (audit), listing & export.


