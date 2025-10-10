## Admin BOT Flows (PL & CC) — Sequential Guide

Audience: Backoffice Admin (L1/L2/Manager), API integrators. This document explains the end‑to‑end flows, APIs, payload contracts, data versioning, and operational rules for reviewing customer applications (PL & CC).

### Key Concepts
- **Bootstrap template (versioned)**: JSONB config per category (`PL`/`CC`) stored in `form_bootstrap_templates`. One active per category. Templates are never deleted, only `active=false`.
- **Version locking**: Each application stores `bootstrap_version` on submit. Admin screens must use this exact version to render steps/fields and policies.
- **Review state (draft)**: Per‑field decisions kept in `application_review_state.state_json` with structure `{ items: FieldReviewItem[], stepNotes: { [stepKey]: string } }`.
- **Non‑sensitive admin edits**: Allowed edits applied directly to payload and audited in `application_edit_history`.
- **Revision (to customer)**: Items marked `toCustomer=true` are materialized to `revision_requests` + `revision_items` with SLA.

### Roles & Levels
- L1 (Maker): Performs manual checking, completes review matrix, prepares revision list, can apply safe edits, proposes decision.
- L2 (Checker/Supervisor): Reviews L1 notes, may add step notes, confirms/adjusts review, approves/rejects or escalates per policy.
- Manager: Final approval as required by policy.

---

## 1) Public (Customer) Preludes

### 1.1 GET Bootstrap (public)
- GET `/api/v1/public/{categoryCode}/bootstrap`
- Returns template + `configVersion` from latest active.

### 1.2 Submit Application (public)
- POST `/api/v1/public/{categoryCode}/applications`
- Server persists:
  - `customer_applications` with `bootstrap_version` (from request `configVersion` or fallback latest active)
  - Timeline `SUBMITTED`

---

## 2) Admin — Shared Contracts

### 2.1 Application Detail (Admin UI data source)
- GET `/api/v1/{cat}/applications/{applicationNo}` (or `/id/{id}`)
- Response (essential parts):
```json
{
  "application": {
    "id": "...",
    "applicationNo": "PL-...",
    "categoryCode": "PL",
    "status": "IN_REVIEW",
    "submittedAt": "2025-10-06T12:34:56Z",
    "bootstrapVersion": "pl-2025.10.01"
  },
  "template": { "version": "pl-2025.10.01", "steps": [ {"key":"step1","title":"Data Pribadi","order":1} ] },
  "allowedActions": ["SAVE_REVIEW","REQUEST_REVISION","APPROVE","REJECT","UPDATE_NON_SENSITIVE","HANDOFF"],
  "fieldPolicies": { "editablePaths": ["personal.email"], "sensitivePaths": ["identification.nik"] },
  "reviewDraft": [ { "path": "personal.phone", "validateOk": false, "toCustomer": true, "revisionValue": "+628...", "note": "Format +62" } ],
  "stepNotes": { "step1": "Periksa ejaan nama sesuai KTP" },
  "reviewMatrix": [
    {
      "stepKey": "step1",
      "key": "personal.firstName",
      "label": "First Name (as per Identity Card)",
      "type": "Text",
      "required": true,
      "visible": true,
      "adminEditable": false,
      "sensitive": false,
      "value": "John",
      "validateOk": true,
      "toCustomer": false,
      "revisionValue": null,
      "note": null
    }
  ],
  "payload": { "personal": {"firstName":"John"} },
  "timeline": [ { "stepKey": "SUBMITTED", "status": "SUCCESS", "checkedAtUtc": "..." } ]
}
```

Notes:
- `reviewMatrix` is server‑composed from: version‑locked template + payload + draft + policies. FE does not need to traverse raw payload.
- `stepNotes` appear on each tab/step (L1/L2 can update). Persisted together with review items.

### 2.2 Save Review Draft
- POST `/api/v1/{cat}/applications/{applicationNo}/review`
- Request body:
```json
{
  "items": [
    { "path": "personal.phone", "validateOk": false, "toCustomer": true, "revisionValue": "+628...", "note": "Format +62" },
    { "path": "employment.companyPhone", "validateOk": true, "toCustomer": false, "note": "Dinormalisasi" }
  ],
  "stepNotes": {
    "step1": "Nama sesuai KTP, email/telepon dicek",
    "step3": "Cek masa kerja dan gaji"
  }
}
```
- Server upsert `application_review_state.state_json` with the above structure and adds timeline `REVIEW_SAVED`.

### 2.3 Submit Revision (materialize from review)
- POST `/api/v1/{cat}/applications/{applicationNo}/review/submit-revision`
- Server reads latest draft → creates `revision_requests` + `revision_items` from items `toCustomer=true`, sets SLA days per product, sends notifications, and writes timeline `REVISION_REQUESTED`.

### 2.4 Apply Admin Edits (non‑sensitive only)
- POST `/api/v1/{cat}/applications/{applicationNo}/edits`
- Request body:
```json
{ "items": [ { "path": "employment.companyPhone", "newValue": "0211234567", "note": "Normalize" } ] }
```
- Server validates path is allowed by policy (`adminEditable=true` and not sensitive), applies JSON patch to payload, persists, and records in `application_edit_history` (with audit columns).

### 2.5 Decision
- PUT `/api/v1/{cat}/applications/{applicationNo}/approve`
- PUT `/api/v1/{cat}/applications/{applicationNo}/reject`
- Server adds timeline (`APPROVED` or `REJECTED` with reason), and triggers downstream actions per product policy.

### 2.6 Timeline & Attachments
- GET `/api/v1/{cat}/applications/{applicationNo}/timeline` → ordered events for right‑side panel.
- Attachments: use "Open Attachment" actions bound to doc types stored in payload (e.g., `documents.ktp`), served via existing file service endpoints.

---

## 3) Level‑Specific Sequential Flows

### 3.1 L1 (Maker)
1. Open application detail → server returns version‑locked `reviewMatrix`, `reviewDraft`, `stepNotes`, `fieldPolicies`.
2. Review each step:
   - Toggle `validateOk`, mark `toCustomer`, input `revisionValue` and `note`.
   - Add `stepNotes` per step (top text area in UI).
3. Save draft → POST `/review`.
4. If needed, request revision → POST `/review/submit-revision`.
5. Apply safe edits if allowed → POST `/edits`.
6. Send to checker (handoff/escalate) or propose decision.

### 3.2 L2 (Checker/Supervisor)
1. Open detail (same contract). See L1 `stepNotes` and field states.
2. Adjust draft if required (save review again).
3. Confirm/request revision or apply allowed edits.
4. Approve/Reject per policy; add decision notes.

---

## 4) Data, Versioning, and Caching
- Applications persist `bootstrap_version`; admin should render using template resolved via:
  1) exact `{category, version}`; fallback → 2) latest active.
- Template/cache key: `{category}:{version}` (TTL configurable; bust on template update).
- All timestamps UTC; audit for every mutating endpoint.

## 5) Security & RBAC
- Endpoints under `/api/v1/{cat}/applications/**` protected by RBAC.
- Sensitive paths never editable through admin edits; FE must rely on `fieldPolicies` but server re‑validates.
- Rate‑limit and structured logging enabled; JWT required.

## 6) Error Semantics (standardized)
- 400 validation, 401 auth, 403 RBAC, 404 not found, 409 conflict, 422 business rule, 429 rate limit, 5xx server.

---

## 7) FieldReviewItem Schema
```json
{
  "path": "string",                 // dot path into payload
  "validateOk": true,
  "toCustomer": false,
  "revisionValue": {},              // any JSON value; FE shows proper editor by field type
  "note": "string"
}
```

## 8) Review State Storage (JSONB)
```json
{
  "items": [ FieldReviewItem, ... ],
  "stepNotes": { "step1": "...", "step2": "..." }
}
```

## 9) Audit & Timeline Events
- `REVIEW_SAVED`, `REVISION_REQUESTED`, `ADMIN_EDITED`, `APPROVED`, `REJECTED`, plus public flow events like `SUBMITTED`, `REVISION_SUBMITTED`.
- `application_edit_history` stores diffs with `created_at/by`, `updated_at/by` populated.

## 10) CC-Specific Notes
- Email OTP validation result is reflected in review; additional card and autopayment sections appear as separate steps.
- Limit band & emboss name are non‑editable; enforce via policy.

## 11) PL-Specific Notes
- Disbursement account validations (bank master, number format) reflected in review; admin edits limited to non‑sensitive formatting.

---

This guide aligns the UI (step tabs, per‑field toggles, per‑step notes) with server‑composed data, ensuring consistency across L1/L2 and preserving template version history for each application.


