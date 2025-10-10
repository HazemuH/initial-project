## Public Microsite — Masters API

Base path: `/api/v1/public/master`

All endpoints return standardized `ApiResponse<T>` wrappers. List endpoints return `ApiResponse<Page<...>>`.

Common query params (supported across endpoints):
- `page` (default 0), `size` (default 20)
- `sort` (e.g., `sort=name,asc`)
- Criteria filtering via `@CriteriaParam` (e.g., `criteria[name]=LIKE:gold`), per internal spec framework

### Data Models
- Master list item (`MasterItemResponse`): `{ id, code, name, sequence, isActive, months? }`
- Postal code item (`PostalCodeDto`): `{ code, areaName, covered }`

### Response Wrapper (example)
```json
{
  "success": true,
  "message": "OK",
  "data": {
    "content": [ { "id": "...", "code": "...", "name": "..." } ],
    "pageable": { "pageNumber": 0, "pageSize": 20 },
    "totalElements": 1,
    "totalPages": 1,
    "size": 20,
    "number": 0,
    "sort": { "sorted": false, "unsorted": true, "empty": true },
    "first": true,
    "last": true,
    "numberOfElements": 1,
    "empty": false
  }
}
```

---

### Religions
- GET `/api/v1/public/master/religions`

### Countries (alias of Nationalities)
- GET `/api/v1/public/master/nationalities` (canonical)

### Postal Codes
- GET `/api/v1/public/master/zips` (canonical)
- Item shape: `PostalCodeDto`

### House Statuses
- GET `/api/v1/public/master/house_statuses` (canonical)

### Educations
- GET `/api/v1/public/master/educations`

### Marital Statuses
- GET `/api/v1/public/master/marital_statuses` (canonical)

### Occupations (alias of Jobs)
- GET `/api/v1/public/master/jobs` (canonical)

### Employment Statuses
- GET `/api/v1/public/master/employment_statuses` (canonical)

### Position Ranks (alias of Job Titles)
- GET `/api/v1/public/master/job_titles` (canonical)

### Industries
- GET `/api/v1/public/master/industries`

### Relationships
- GET `/api/v1/public/master/relationships`

### Loan Tenors
- GET `/api/v1/public/master/loan_tenors` (canonical)
- Notes: sorted by `months` ascending

### Loan Purposes
- GET `/api/v1/public/master/loan_purposes` (canonical)

### Banks
- GET `/api/v1/public/master/banks`

### Autodebit Modes
- GET `/api/v1/public/master/autodebit_modes` (canonical)

---

### Sample Responses

Religions (MasterItemResponse):
```json
{
  "success": true,
  "message": "OK",
  "data": {
    "content": [
      { "id": "1", "code": "ISL", "name": "Islam", "sequence": 1, "isActive": true }
    ],
    "pageable": { "pageNumber": 0, "pageSize": 20 },
    "totalElements": 1,
    "totalPages": 1,
    "size": 20,
    "number": 0,
    "sort": { "sorted": false, "unsorted": true, "empty": true },
    "first": true,
    "last": true,
    "numberOfElements": 1,
    "empty": false
  }
}
```

Postal Codes (PostalCodeDto):
```json
{
  "success": true,
  "message": "OK",
  "data": {
    "content": [
      { "code": "10210", "areaName": "Jakarta Pusat", "covered": true }
    ],
    "pageable": { "pageNumber": 0, "pageSize": 20 },
    "totalElements": 1,
    "totalPages": 1,
    "size": 20,
    "number": 0,
    "sort": { "sorted": false, "unsorted": true, "empty": true },
    "first": true,
    "last": true,
    "numberOfElements": 1,
    "empty": false
  }
}
```

Loan Tenors (MasterItemResponse with months):
```json
{
  "success": true,
  "message": "OK",
  "data": {
    "content": [
      { "id": "12m", "code": "12", "name": "12 Months", "months": 12, "sequence": 1, "isActive": true }
    ],
    "pageable": { "pageNumber": 0, "pageSize": 20 },
    "totalElements": 1,
    "totalPages": 1,
    "size": 20,
    "number": 0,
    "sort": { "sorted": true, "unsorted": false, "empty": false },
    "first": true,
    "last": true,
    "numberOfElements": 1,
    "empty": false
  }
}
```


