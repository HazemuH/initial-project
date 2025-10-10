## Master Admin API Contract (CRUD)

All master endpoints follow the same contract and use the shared DTOs below.

- Request DTO (create/update):
```json
{
  "code": "STRING",
  "name": "STRING",
  "sequence": 0,
  "isActive": true
}
```

- Response DTO (item):
```json
{
  "id": "UUID",
  "code": "STRING",
  "name": "STRING",
  "sequence": 0,
  "isActive": true
}
```

- List endpoint supports Criteria + Pageable:
  - Common filters: `code`, `name`, `isActive`, `sequence`
  - Pagination: `page`, `size`, `sort`

- Standard responses use `ApiResponse<T>` with 200/201/204 codes.
- Security: `@PreAuthorize("hasPermission('<MENU>','<ACTION>')")`
- Audit: `@Audit(menu = '<MENU>', action = 'CREATE|UPDATE|DELETE')`

### Endpoints (per master)

Pattern per resource R at path `/api/v1/core/master/<path>`:
- GET `/api/v1/core/master/<path>` → list (200)
- GET `/api/v1/core/master/<path>/{id}` → get by id (200)
- POST `/api/v1/core/master/<path>` → create (201)
- PUT `/api/v1/core/master/<path>/{id}` → update (200)
- DELETE `/api/v1/core/master/<path>/{id}` → delete (204)

| Master | Path | Menu (READ/CREATE/UPDATE/DELETE) |
|---|---|---|
| Bank | `/api/v1/core/master/banks` | `MASTER_BANK` |
| Religion | `/api/v1/core/master/religions` | `MASTER_RELIGION` |
| Nationality | `/api/v1/core/master/nationalities` | `MASTER_NATIONALITY` |
| Industry | `/api/v1/core/master/industries` | `MASTER_INDUSTRY` |
| Employment Status | `/api/v1/core/master/employment-statuses` | `MASTER_EMPLOYMENT_STATUS` |
| Job/Occupation | `/api/v1/core/master/jobs` | `MASTER_JOB` |
| Job Title (CC) | `/api/v1/core/master/job-titles` | `MASTER_JOB_TITLE` |
| House Status (CC) | `/api/v1/core/master/house-statuses` | `MASTER_HOUSE_STATUS` |
| Customer Category (CC) | `/api/v1/core/master/customer-categories` | `MASTER_CUSTOMER_CATEGORY` |
| Loan Purpose (PL) | `/api/v1/core/master/loan-purposes` | `MASTER_LOAN_PURPOSE` |
| Loan Tenor (PL) | `/api/v1/core/master/loan-tenors` | `MASTER_LOAN_TENOR` |
| Credit Limit Band (CC) | `/api/v1/core/master/credit-limit-bands` | `MASTER_CREDIT_LIMIT_BAND` |
| Emergency Relationship | `/api/v1/core/master/emergency-relations` | `MASTER_EMERGENCY_RELATION` |
| Autodebit Mode (CC) | `/api/v1/core/master/autodebit-modes` | `MASTER_AUTODEBIT_MODE` |
| Education (PL) | `/api/v1/core/master/educations` | `MASTER_EDUCATION` |

### Example — Bank

- List
```
GET /api/v1/core/master/banks?code=097&isActive=true&page=0&size=20&sort=sequence,asc
200 { "success": true, "data": { "content": [ {"id":"...","code":"097","name":"Bank Mayapada","sequence":1,"isActive":true} ] } }
```

- Create
```json
POST /api/v1/core/master/banks
{
  "code": "097",
  "name": "Bank Mayapada",
  "sequence": 1,
  "isActive": true
}
```
201 with created item

- Sample Responses
  - 200 OK (list):
  ```json
  {
    "success": true,
    "message": "OK",
    "data": {
      "content": [
        {
          "id": "b6f7a0b8-9d3b-4c1a-8c69-0a1a2b3c4d5e",
          "code": "097",
          "name": "Bank Mayapada",
          "sequence": 1,
          "isActive": true
        }
      ],
      "pageable": { "pageNumber": 0, "pageSize": 20 },
      "totalElements": 1,
      "totalPages": 1
    },
    "timestamp": "2025-10-08T10:00:00Z"
  }
  ```

  - 201 Created (create):
  ```json
  {
    "success": true,
    "message": "Created",
    "data": {
      "id": "b6f7a0b8-9d3b-4c1a-8c69-0a1a2b3c4d5e",
      "code": "097",
      "name": "Bank Mayapada",
      "sequence": 1,
      "isActive": true
    },
    "timestamp": "2025-10-08T10:00:00Z"
  }
  ```

  - 200 OK (get by id):
  ```json
  {
    "success": true,
    "message": "OK",
    "data": {
      "id": "b6f7a0b8-9d3b-4c1a-8c69-0a1a2b3c4d5e",
      "code": "097",
      "name": "Bank Mayapada",
      "sequence": 1,
      "isActive": true
    },
    "timestamp": "2025-10-08T10:00:00Z"
  }
  ```

  - 200 OK (update):
  ```json
  {
    "success": true,
    "message": "Updated",
    "data": {
      "id": "b6f7a0b8-9d3b-4c1a-8c69-0a1a2b3c4d5e",
      "code": "097",
      "name": "Bank Mayapada Tbk",
      "sequence": 2,
      "isActive": true
    },
    "timestamp": "2025-10-08T10:00:00Z"
  }
  ```

  - 204 No Content (delete):
  ```json
  {
    "success": true,
    "message": "Deleted",
    "timestamp": "2025-10-08T10:00:00Z"
  }
  ```

### Notes
- All masters reuse the same request/response DTOs to keep FE integration simple.
- Additional fields (khusus beberapa master) dapat ditambahkan di DTO khusus bila diperlukan; kontrak dasar di atas tetap berlaku.

