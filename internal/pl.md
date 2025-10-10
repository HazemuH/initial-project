### Public APIs (Customer)

- GET /api/v1/public/pl/bootstrap
  Used in: Pre-entry (before Step 1); drives rendering for Steps 1–6
  Request: none
  Response:
  {
    "configVersion": "pl-2025.10.01",
    "steps": [...],
    "submit": { "payloadMapping": { ... } }
  }

- GET /api/v1/public/pl/coverage?postal=12110
  Used in: Pre-entry gating (Step 0: Domicile verification)
  Response:
  {
    "covered": true,
    "areaName": "Area 12110"
  }

- POST /api/v1/public/pl/files/{docType}
  Used in: Step 1 Upload Documents (also for customer revision re-uploads)
  Content-Type: multipart/form-data
  Response:
  { "fileId": "<uuid>" }

- GET /api/v1/public/pl/applications/{applicationNo}/status
  Used in: Global status check (any step)
  Response:
  {
    "status": "IN_REVISION|IN_DATA_VALIDATION|...",
    "lastUpdateUtc": "...",
    "timeline": [ { "stepKey": "SUBMITTED", "status":"SUCCESS", "message":"...", "checkedAtUtc":"..." } ]
  }

- GET /api/v1/public/pl/applications/{applicationNo}/revision
  Used in: Customer Revision (may include fields/docs from Steps 1–6)
  Response:
  {
    "dueDateUtc": "...",
    "templateVersion": "pl-2025.10.01",
    "items": [
      {
        "kind": "FIELD",
        "stepKey": "STEP_2_PERSONAL",
        "key": "names.fullName",
        "widget": "Text",
        "label": { "en": "Full Name (ID)", "id": "Nama Lengkap sesuai Kartu Identitas" },
        "required": true,
        "visibleIf": null,
        "requiredRule": null,
        "help": null,
        "props": { "maxLength": 80 },
        "validation": { "regex": "^[A-Za-zÀ-ÖØ-öø-ÿ' .-]{1,80}$" },
        "value": "John Doe",
        "reason": "Sesuai identitas (KTP/Passport)"
      },
      {
        "kind": "FIELD",
        "stepKey": "STEP_3_EMPLOYMENT",
        "key": "employmentStatusGroup.job",
        "widget": "Select",
        "label": { "en": "Occupation", "id": "Pekerjaan" },
        "required": true,
        "options": null,
        "optionsSource": {
          "slug": "jobs",
          "source": "master",
          "labelField": { "en": "name", "id": "name" },
          "valueField": "code",
          "queryDefaults": { "page": 0, "size": 50, "sort": ["sequence,ASC"] }
        },
        "value": "EMP",
        "reason": "Pilih kode pekerjaan yang sesuai"
      },
      {
        "kind": "DOC",
        "stepKey": "STEP_1_UPLOAD",
        "key": "payslip",
        "widget": "UploadFile",
        "label": { "en": "Payslip/Other Bank Credit Card", "id": "Slip Gaji/Kartu Kredit Bank Lain" },
        "required": true,
        "bind": { "docType": "PAYSLIP" },
        "props": { "accept": ["application/pdf","image/jpeg","image/png"], "maxSizeMB": 5 },
        "currentFileId": "096cc57d-...",
        "reason": "Slip gaji bulan terakhir"
      }
    ]
  }

  Notes (alignment with PL.json):
  - item.key uses UI path from stepConfig/postFlow (e.g., names.fullName, employmentStatusGroup.job, payslip)
  - widget/label/help/props/visibleIf/required/requiredRule/options come directly from PL.json
  - For master-driven selects, server returns optionsSource matching PL.json (slug/source/labelField/valueField/queryDefaults/dependsOn/queryParamBindings)
  - value is resolved from current payload via submit.payloadMapping in PL.json; DOC uses documents.<DOC_TYPE>
  - reason is from admin’s revision_items.reason

- POST /api/v1/public/pl/applications/{applicationNo}/revision
  Used in: Customer Revision submission (correct fields/docs across Steps 1–6)
  Request:
  {
    "items": [
      { "kind":"FIELD", "key":"employment.jobCode", "value":"ENG" },
      { "kind":"DOC", "key":"PAYSLIP", "fileId":"<uuid>" }
    ]
  }
  Response:
  { "accepted": true }

### Admin APIs (Backoffice)

- GET /api/v1/pl/applications/{applicationNo}
  Used in: Admin L1/L2 detail view for Steps 1–6 (tabbed)
  Response:
  {
    "id":"...",
    "applicationNo":"PL-...",
    "categoryCode":"PL",
    "status":"READY_TO_REVIEW|IN_REVISION|...",
    "submittedAt":"...",
    "payload": { ... },
    "bootstrap": { ... },
    "labels": { "employment.jobCode":"Occupation", ... },
    "fieldPolicies": { "editablePaths":[], "sensitivePaths":[] },
    "reviewMatrix": [
      {
        "stepKey":"STEP_3_EMPLOYMENT",
        "key":"employment.jobCode",
        "label":"Occupation",
        "type":"Select",
        "required":true,
        "visible":true,
        "adminEditable":true,
        "sensitive":false,
        "value":"EMP",
        "validateOk":false,
        "toCustomer":true,
        "revisionValue": null,
        "note": "Pilih sesuai"
      }
    ],
    "fieldReview": [ /* latest draft items if any */ ],
    "stepNotesLatest": { "STEP_1_UPLOAD":"Reupload slip gaji" },
    "stepNotesHistory": { "STEP_1_UPLOAD": [ {"role":"L1","actor":"makerA","message":"Cek NPWP","createdAtUtc":"..."} ] },
    "cycleNo": 2,
    "revision": { "status":"OPEN", "dueDateUtc":"...", "items":[ {"kind":"DOC","key":"PAYSLIP","reason":"","required":true} ] }
  }

- POST /api/v1/pl/applications/{applicationNo}/review
  Used in: Admin L1 single submit (per tab or all steps); reviewMatrix-only (no separate edits/options)
  Request:
  {
    "items": [ { "path":"employment.jobCode", "validateOk":false, "toCustomer":true, "revisionValue":"ENG", "note":"Pilih sesuai" } ],
    "stepNotes": { "STEP_3_EMPLOYMENT": "Cek pekerjaan" }
  }
  Response: { "message":"Saved" }
  Server effects:
  - Save/overwrite draft; append L1 step notes (history); timeline REVIEW_SAVED
  - Admin edits via reviewMatrix: untuk field adminEditable=true dengan toCustomer=false dan memiliki revisionValue → server terapkan langsung ke payload sebagai non-sensitive edit (audit ADMIN_EDITED)
  - Auto-next tanpa options: jika ada supervisor → READY_TO_REVIEW + HANDOFF_L2; jika tidak → IN_DATA_VALIDATION + VALIDATION_STARTED + trigger pipeline

- PUT /api/v1/pl/applications/{applicationNo}/approve
  Used in: Admin L2 across all steps; routes to revision or validation based on flags
  Request:
  { "notes": "Catatan L2 opsional" }
  Response 202 (revision):
  { "action":"REVISION_REQUESTED", "application": { ...detail dto... } }
  Response 200 (move to validation):
  { "action":"MOVED_TO_VALIDATION", "application": { ...detail dto... } }

- PUT /api/v1/pl/applications/{applicationNo}/reject
  Used in: Admin L2 final decision (overall)
  Request:
  { "reasonCode":"DATA_MISMATCH", "notes":"..." }
  Response:
  { "action":"REJECTED", "application": { ...detail dto... } }

- GET /api/v1/pl/applications/{applicationNo}/timeline
  Used in: Right-side panel timeline (global)
  Response:
  [ { "stepKey":"SUBMITTED", "status":"SUCCESS", "message":"...", "checkedAtUtc":"..." } ]

Notes:
- Status: NEED_CHECK, READY_TO_REVIEW, IN_REVISION, IN_DATA_VALIDATION, READY_TO_SENT, APPROVED, REJECTED.
- Review matrix is server-composed; FE renders from reviewMatrix and uses labels, stepNotesLatest; history available via stepNotesHistory.
- Documents revision uses keys under documents.<DOC_TYPE> in server, but customer submits via DOC kind with fileId.
