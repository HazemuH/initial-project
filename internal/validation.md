# PL/CC – Validation, Review, and Batch Flow

## Final Flow – 06 Oct 2025 (BMI)

1) Customer Submit → BOT
- Status awal: `NEED_CHECK`.
- Dedup lokal by NIK + status aplikasi:
  - Jika pernah REJECT by system BOT → pengajuan baru hanya boleh ≥ H+8 dari tanggal reject.
  - Jika pernah REJECT by analyst → pengajuan baru hanya boleh ≥ 6 bulan dari tanggal reject.

2) Admin Level 1 (Lv1)
- Periksa data; boleh langsung koreksi field non‑sensitive.
- Field sensitive diberi flag per‑field → “return to customer”.

3) Trend Micro AV Scan (Scheduler)
- Scheduler berjalan +6 jam setelah EOD (konfigurasi parameter).
- AV agent akan menghapus file yang terdeteksi malware.
- BOT mengevaluasi file yang terhapus → data kembali ke Lv1 untuk diputuskan apakah perlu flag revisi ke customer.

4) Admin Level 2 (Lv2)
- Setelah scan selesai, data diteruskan ke Lv2 (jika ada supervisor/reportTo).
- Jika tidak ada supervisor → bypass Lv2, lanjut ke tahap validasi data.
- Jika ada supervisor, Lv2 memutuskan:
  - Reject → kembali ke Lv1.
  - Approve → lanjut ke validasi data.

5) IN_DATA_VALIDATION (Pipeline)
- Dedup core bank: Inquiry CIF by Credit Card.
  - Jika found → Dedup CardWorks → AML WLF → AML CDD → DHN.
  - Jika salah satu AML/DHN gagal → REJECT.
- Jika dedup core bank/CardWorks not found → lanjut Dukcapil (verifikasi NIK).
- Jika NIK valid & seluruh validasi clean → status `READY_TO_SENT`.

6) Kompilasi & Pengiriman ke Bank (SFTP)
- Sistem membangun file Excel untuk aplikasi `READY_TO_SENT`.
- Scheduler memindahkan file Excel ke SFTP outbound; status → `IN_REVIEW` (menunggu hasil bank).

7) Hasil dari Bank (SFTP inbound)
- Scheduler memproses file hasil dari bank dan memperbarui status per aplikasi:
  - `APPROVED` → selesai.
  - `REJECT` by Analyst → pengajuan ulang hanya boleh > 6 bulan dari tanggal reject.

Catatan: Flow di bawah (“Generic Model”) tetap relevan sebagai baseline; finalisasi di atas adalah versi yang diberlakukan per 06 Okt 2025.

This document outlines the end-to-end status machine, review levels, validation pipeline, and batch integration for Personal Loan (PL) and Credit Card (CC) applications in BOT.

## Status Model (High-Level)

- NEED_CHECK → (optional) IN_REVISION → READY_TO_REVIEW (if L2 exists) → IN_DATA_VALIDATION → READY_TO_SENT → IN_REVIEW → APPROVED | REJECTED

Notes:
- READY_TO_REVIEW and IN_REVIEW may be skipped depending on configuration and supervisor availability.
- All timestamps are UTC.

## 1) On Submit (Customer → BOT)

1. Receive application (payload JSON) under category `PL|CC`.
2. Initial status: `NEED_CHECK`.
3. Local dedup (BOT DB) by NIK:
   - If there exists an active application (status NOT in {APPROVED, REJECTED}) with same NIK → immediately set `REJECTED` (reason = DUPLICATE_ACTIVE), add timeline `DEDUP_LOCAL_REJECTED`.
   - Else → store application, timeline `SUBMITTED`.

## 2) Admin L1 Review

- L1 actions on `NEED_CHECK`:
  - Edit non‑sensitive fields directly (apply patch to payload JSON). Store change log in `application_edit_history`.
  - Mark fields to be revised by customer (per‑field flags). When clicking “Request Revision”: create `revision_requests` + `revision_items` with SLA (config), set status `IN_REVISION`, timeline `REVISION_REQUESTED`.
- Handoff after L1 done (no revision to customer):
  - Determine supervisor dynamically (reportTo of L1). If exists → `READY_TO_REVIEW`, assign to L2, timeline `HANDOFF_L2`.
  - If no supervisor → skip L2, go to `IN_DATA_VALIDATION`, timeline `VALIDATION_STARTED`.

## 3) Admin L2 Review (if applicable)

- Status: `READY_TO_REVIEW` → L2 starts → `IN_REVIEW` (internal review context), or goes directly to `IN_DATA_VALIDATION` based on policy.
- At L2, the same rules for edit non‑sensitive vs request revision apply (rare in L2 – prefer L1). Handoff to validation pipeline when done.

## 4) IN_DATA_VALIDATION – External Checks Pipeline

Pipeline runs while status remains `IN_DATA_VALIDATION`:

1. Dedup core bank (inquiry CIF by CC):
   - Endpoint: `serviceName: inquiryCIFbyCC` (see integration specs).
   - If found → proceed to 2; if not found → go to Dukcapil (5).
2. Dedup CardWorks:
   - If found → proceed to AML WLF (3); if not found → go to Dukcapil (5).
3. AML WLF (watch list filtering):
   - If pass → 4; else → REJECTED (reason=WLF_FAIL).
4. AML CDD (customer due diligence):
   - If pass → 6; else → REJECTED (reason=CDD_FAIL).
5. Dukcapil (NIK verification):
   - If verified → proceed; else → REJECTED (reason=DUKCAPIL_FAIL).
6. DHN (if required by policy):
   - If pass → proceed; else → REJECTED (reason=DHN_FAIL).
7. All checks pass → set status `READY_TO_SENT`, timeline `VALIDATION_PASSED`.

Notes:
- All external calls are retried with backoff; add circuit breaker.
- Validation outcomes are recorded in timeline, and optionally normalized in `application_validation_log` (future scope) if needed for analytics.

## 5) Batch – Outbound to Bank (SFTP)

- Scheduler (cron from config) selects applications in `READY_TO_SENT`, builds batch files, and uploads to SFTP (outbound folder).
- After upload success → set status `IN_REVIEW`, timeline `FILE_SENT` (include batch id/filename).

## 6) Batch – Inbound Result from Bank (SFTP)

- Scheduler (cron) consumes result files from inbound folder.
- For each application in the result file: set final status `APPROVED` or `REJECTED`, timeline `RESULT_APPLIED` with reason/code.

## 7) Review Levels (Config & Dynamic Behavior)

- Config: `applications.review.levels.{PL|CC}` = 1 or 2 (default 2).
- If `levels=1`, skip L2 nodes (`READY_TO_REVIEW`, `IN_REVIEW` for L2) and transition directly to validation after L1.
- Dynamic supervisor check: when handing off from L1, lookup `reportTo`.
  - If `reportTo` exists → use L2 path; otherwise treat as `levels=1` for that application.

## 8) Field Review and Edits

- Draft review state per field (validateOk, toCustomer, revisionValue, note) stored as JSONB at application level to simplify writes:
  - Table: `application_review_state` (application_id FK, state_json JSONB, updated_at/by).
  - On “Request Revision”: read draft state (toCustomer=true) and materialize to `revision_requests` + `revision_items`. This becomes the canonical record for customer revisions.
- Non‑sensitive admin edits:
  - Apply JSON patch to payload; record diff to `application_edit_history` (application_id, path, old_value, new_value, actor, time, note).

## 9) Persistence & Audit Tables

- `customer_applications` (id, application_no, category_code, status, payload_json, submitted_at, assignee_user_id, review_level, audit fields)
- `application_timeline` (application_id, step_key, status, message, checked_at)
- `revision_requests`, `revision_items` (existing public revision flow)
- `application_review_state` (application_id, state_json, updated_at/by)
- `application_edit_history` (application_id, path, old_value, new_value, note, actor, acted_at)

## 10) API (Admin)

- GET `/api/v1/{cat}/applications` – list with Criteria + Pageable (spec builder)
- GET `/api/v1/{cat}/applications/{applicationNo}` or `/id/{id}` – detail
- POST `/api/v1/{cat}/applications/{applicationNo}/review` – save draft review matrix (JSONB)
- POST `/api/v1/{cat}/applications/{applicationNo}/review/submit-revision` – materialize to `revision_requests`(+items)
- POST `/api/v1/{cat}/applications/{applicationNo}/edits` – apply non‑sensitive edits
- PUT `/api/v1/{cat}/applications/{applicationNo}/approve` | `/reject`
- GET `/api/v1/{cat}/applications/{applicationNo}/timeline`

## 11) Security & Roles

- RBAC: `PL_APPLICATION` | `CC_APPLICATION` with READ/UPDATE/DECIDE/DELETE
- L2 actions restricted to Supervisor; when system detects no supervisor, L2 paths disabled.

## 12) Configuration Keys (examples)

- `applications.review.levels.pl|cc` – 1 or 2
- `applications.revision.sla-days.pl|cc` – default 7
- `sftp.outbound.host|port|user|key|path`
- `sftp.inbound.host|port|user|key|path`
- `scheduler.outbound.cron`, `scheduler.inbound.cron`, `batch.max-size`
- External integrations (core bank, CardWorks, AML WLF/CDD, DHN, Dukcapil): baseUrl, credentials, timeouts, retries

## 13) Allowed Actions (sent to FE – optional helper)

- Calculated per application (status + role + supervisor existence):
  - `SAVE_REVIEW`, `REQUEST_REVISION`, `UPDATE_NON_SENSITIVE`, `APPROVE`, `REJECT`, `HANDOFF_TO_L2`, `START_VALIDATION`
- FE can enable/disable buttons without hardcoding rules.

---
This flow keeps customer‑visible revisions canonical in `revision_requests/items`, uses a lightweight JSONB draft for admin field review, and centralizes state changes in `application_timeline` for auditability.


