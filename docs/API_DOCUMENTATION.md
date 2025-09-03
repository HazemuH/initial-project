# BOT API Documentation

## Table of Contents
1. [Overview](#overview)
2. [Authentication](#authentication)
3. [Request/Response Format](#requestresponse-format)
4. [Error Handling](#error-handling)
5. [Rate Limiting](#rate-limiting)
6. [API Endpoints](#api-endpoints)
   - [Authentication Endpoints](#authentication-endpoints)
   - [User Management Endpoints](#user-management-endpoints)
   - [Role Management Endpoints](#role-management-endpoints)
   - [Permission Management Endpoints](#permission-management-endpoints)
   - [Security Policy Endpoints](#security-policy-endpoints)
   - [Session Management Endpoints](#session-management-endpoints)
   - [Application Endpoints (PL & CC)](#application-endpoints-pl--cc)
   - [Validation Endpoints](#validation-endpoints)
   - [Campaign Management Endpoints](#campaign-management-endpoints)
   - [Referral Code Endpoints](#referral-code-endpoints)
   - [Product Management Endpoints](#product-management-endpoints)
   - [Whistleblowing Endpoints](#whistleblowing-endpoints)
   - [Audit Log Endpoints](#audit-log-endpoints)
   - [Notifications Endpoints](#notifications-endpoints)
   - [Public Web Endpoints](#public-web-endpoints)
   - [Health and Readiness](#health-and-readiness)
7. [Webhooks](#webhooks)
8. [WebSocket Events](#websocket-events)

## Overview

The BOT API is a RESTful service that provides secure authentication, authorization, and user management capabilities for Bank Mayapada's internal systems.

> Last updated: August 2025

### Base URLs
- Development: `http://localhost:8080`
- Staging: `https://api-staging.bankmayapada.co.id`
- Production: `https://api.bankmayapada.co.id`

### API Versioning
All API endpoints are versioned. The current version is `v1`. Version is included in the URL path:
```
/api/v1/endpoint
```

## Authentication

The API supports two authentication methods:

### 1. Form-based Authentication (Web UI)
Used for web applications with session management.

#### Superadmin Login
```http
POST /auth/superadmin/login
Content-Type: application/x-www-form-urlencoded

username=superadmin&password=SecurePassword123!
```

#### Regular User Login
```http
POST /auth/user/login
Content-Type: application/x-www-form-urlencoded

username=john.doe&password=UserPassword123!
```

### 2. JWT Authentication (API)
Used for programmatic access and mobile applications.

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "api_user",
  "password": "ApiPassword123!"
}
```

#### Response
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "username": "api_user",
      "email": "api_user@bankmayapada.co.id",
      "userType": "REGULAR"
    }
  },
  "timestamp": "2024-11-27T10:30:00Z"
}
```

#### Using the Token
Include the access token in the Authorization header:
```http
GET /api/v1/users/profile
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Request/Response Format

### Standard Request Headers
```http
Content-Type: application/json
Accept: application/json
X-Request-ID: 550e8400-e29b-41d4-a716-446655440000
X-Client-Version: 1.0.0
```

### Standard Response Format

#### Success Response
```json
{
  "success": true,
  "data": {
    // Response data here
  },
  "meta": {
    "page": 1,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5
  },
  "timestamp": "2024-11-27T10:30:00Z"
}
```

#### Error Response
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [
      {
        "field": "email",
        "message": "Invalid email format"
      }
    ]
  },
  "timestamp": "2024-11-27T10:30:00Z"
}
```

## Error Handling

### HTTP Status Codes
| Status Code | Description |
|-------------|-------------|
| 200 | OK - Request succeeded |
| 201 | Created - Resource created successfully |
| 204 | No Content - Request succeeded with no response body |
| 400 | Bad Request - Invalid request format |
| 401 | Unauthorized - Authentication required |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource not found |
| 409 | Conflict - Resource already exists |
| 422 | Unprocessable Entity - Validation failed |
| 429 | Too Many Requests - Rate limit exceeded |
| 500 | Internal Server Error |
| 503 | Service Unavailable |

### Error Codes
| Code | Description |
|------|-------------|
| `AUTH_FAILED` | Authentication failed |
| `TOKEN_EXPIRED` | JWT token has expired |
| `TOKEN_INVALID` | Invalid JWT token |
| `INSUFFICIENT_PERMISSIONS` | User lacks required permissions |
| `VALIDATION_ERROR` | Request validation failed |
| `RESOURCE_NOT_FOUND` | Requested resource not found |
| `DUPLICATE_RESOURCE` | Resource already exists |
| `RATE_LIMIT_EXCEEDED` | Too many requests |
| `ACCOUNT_LOCKED` | User account is locked |
| `PASSWORD_EXPIRED` | User password has expired |

## Rate Limiting

Rate limits are enforced per IP address and user:

| Endpoint Type | Limit | Window |
|---------------|-------|--------|
| Authentication | 5 requests | 1 minute |
| API (authenticated) | 100 requests | 1 minute |
| API (unauthenticated) | 20 requests | 1 minute |

Rate limit headers:
```http
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1701081600
```

## API Endpoints

### Authentication Endpoints

#### Login
```http
POST /api/v1/auth/login
```

Request:
```json
{
  "username": "john.doe",
  "password": "SecurePassword123!"
}
```

Response:
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJSUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJSUzI1NiIs...",
    "tokenType": "Bearer",
    "expiresIn": 900
  }
}
```

#### Refresh Token
```http
POST /api/v1/auth/refresh
```

Request:
```json
{
  "refreshToken": "eyJhbGciOiJSUzI1NiIs..."
}
```

Response:
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJSUzI1NiIs...",
    "tokenType": "Bearer",
    "expiresIn": 900
  }
}
```

#### Logout
```http
POST /api/v1/auth/logout
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "message": "Logged out successfully"
}
```

#### Verify Token
```http
GET /api/v1/auth/verify
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "data": {
    "valid": true,
    "username": "john.doe",
    "expiresAt": "2024-11-27T11:00:00Z"
  }
}
```

### User Management Endpoints

#### List Users
```http
GET /api/v1/users?page=0&size=20&sort=username,asc&search=john
Authorization: Bearer {token}
```

Query Parameters:
- `page` (optional): Page number (0-based)
- `size` (optional): Page size (default: 20, max: 100)
- `sort` (optional): Sort field and direction
- `search` (optional): Search term
- `department` (optional): Filter by department
- `status` (optional): Filter by status (ACTIVE, INACTIVE, LOCKED)

Response:
```json
{
  "success": true,
  "data": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "username": "john.doe",
      "email": "john.doe@bankmayapada.co.id",
      "displayName": "John Doe",
      "department": "Technology",
      "employeeId": "EMP001",
      "status": "ACTIVE",
      "userType": "REGULAR",
      "lastLoginAt": "2024-11-27T09:00:00Z",
      "createdAt": "2024-01-01T00:00:00Z"
    }
  ],
  "meta": {
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5
  }
}
```

#### Get User Details
```http
GET /api/v1/users/{userId}
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "username": "john.doe",
    "email": "john.doe@bankmayapada.co.id",
    "displayName": "John Doe",
    "department": "Technology",
    "employeeId": "EMP001",
    "phoneNumber": "+628123456789",
    "status": "ACTIVE",
    "userType": "REGULAR",
    "roles": [
      {
        "id": "role-123",
        "name": "USER",
        "description": "Standard user role"
      }
    ],
    "lastLoginAt": "2024-11-27T09:00:00Z",
    "passwordChangedAt": "2024-10-01T00:00:00Z",
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-11-27T10:00:00Z"
  }
}
```

#### Create User
```http
POST /api/v1/users
Authorization: Bearer {token}
```

Request:
```json
{
  "username": "new.user",
  "email": "new.user@bankmayapada.co.id",
  "displayName": "New User",
  "department": "Technology",
  "employeeId": "EMP002",
  "phoneNumber": "+628123456789",
  "roleIds": ["role-123", "role-456"],
  "temporaryPassword": "TempPass123!"
}
```

Response:
```json
{
  "success": true,
  "data": {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "username": "new.user",
    "email": "new.user@bankmayapada.co.id",
    "displayName": "New User",
    "status": "ACTIVE",
    "passwordChangeRequired": true,
    "createdAt": "2024-11-27T10:30:00Z"
  }
}
```

#### Update User
```http
PUT /api/v1/users/{userId}
Authorization: Bearer {token}
```

Request:
```json
{
  "email": "updated.email@bankmayapada.co.id",
  "displayName": "Updated Name",
  "department": "Finance",
  "phoneNumber": "+628123456790",
  "status": "ACTIVE"
}
```

Response:
```json
{
  "success": true,
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "username": "john.doe",
    "email": "updated.email@bankmayapada.co.id",
    "displayName": "Updated Name",
    "department": "Finance",
    "updatedAt": "2024-11-27T10:35:00Z"
  }
}
```

#### Delete User
```http
DELETE /api/v1/users/{userId}
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "message": "User deleted successfully"
}
```

#### Reset User Password
```http
POST /api/v1/users/{userId}/reset-password
Authorization: Bearer {token}
```

Request:
```json
{
  "temporaryPassword": "NewTempPass123!",
  "requireChange": true
}
```

Response:
```json
{
  "success": true,
  "message": "Password reset successfully"
}
```

#### Get User Sessions
```http
GET /api/v1/users/{userId}/sessions
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "data": [
    {
      "id": "session-123",
      "sessionId": "SESS123456",
      "loginAt": "2024-11-27T09:00:00Z",
      "lastActivityAt": "2024-11-27T10:30:00Z",
      "expiresAt": "2024-11-27T17:00:00Z",
      "ipAddress": "192.168.1.100",
      "userAgent": "Mozilla/5.0...",
      "status": "ACTIVE"
    }
  ]
}
```

### Role Management Endpoints

#### List Roles
```http
GET /api/v1/roles
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "data": [
    {
      "id": "role-123",
      "code": "USER",
      "name": "Standard User",
      "description": "Basic user role with standard permissions",
      "isSystemRole": false,
      "isActive": true,
      "permissions": [
        {
          "id": "perm-123",
          "code": "USER_READ",
          "name": "Read Users",
          "resource": "USER",
          "action": "READ"
        }
      ],
      "userCount": 150,
      "createdAt": "2024-01-01T00:00:00Z"
    }
  ]
}
```

#### Create Role
```http
POST /api/v1/roles
Authorization: Bearer {token}
```

Request:
```json
{
  "code": "MANAGER",
  "name": "Manager",
  "description": "Manager role with elevated permissions",
  "permissionIds": ["perm-123", "perm-456", "perm-789"]
}
```

Response:
```json
{
  "success": true,
  "data": {
    "id": "role-456",
    "code": "MANAGER",
    "name": "Manager",
    "description": "Manager role with elevated permissions",
    "isSystemRole": false,
    "isActive": true,
    "createdAt": "2024-11-27T10:40:00Z"
  }
}
```

#### Update Role
```http
PUT /api/v1/roles/{roleId}
Authorization: Bearer {token}
```

Request:
```json
{
  "name": "Senior Manager",
  "description": "Senior manager role with additional permissions",
  "permissionIds": ["perm-123", "perm-456", "perm-789", "perm-012"]
}
```

Response:
```json
{
  "success": true,
  "data": {
    "id": "role-456",
    "code": "MANAGER",
    "name": "Senior Manager",
    "description": "Senior manager role with additional permissions",
    "updatedAt": "2024-11-27T10:45:00Z"
  }
}
```

#### Delete Role
```http
DELETE /api/v1/roles/{roleId}
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "message": "Role deleted successfully"
}
```

#### Assign Role to Users
```http
POST /api/v1/roles/{roleId}/users
Authorization: Bearer {token}
```

Request:
```json
{
  "userIds": ["user-123", "user-456", "user-789"]
}
```

Response:
```json
{
  "success": true,
  "data": {
    "assigned": 3,
    "failed": 0
  }
}
```

### Permission Management Endpoints

#### List Permissions
```http
GET /api/v1/permissions?resource=USER&action=READ
Authorization: Bearer {token}
```

Query Parameters:
- `resource` (optional): Filter by resource type
- `action` (optional): Filter by action type
- `module` (optional): Filter by module

Response:
```json
{
  "success": true,
  "data": [
    {
      "id": "perm-123",
      "code": "USER_READ",
      "name": "Read Users",
      "description": "Permission to view user information",
      "resource": "USER",
      "action": "READ",
      "module": "USER_MANAGEMENT",
      "isActive": true
    },
    {
      "id": "perm-456",
      "code": "USER_CREATE",
      "name": "Create Users",
      "description": "Permission to create new users",
      "resource": "USER",
      "action": "CREATE",
      "module": "USER_MANAGEMENT",
      "isActive": true
    }
  ]
}
```

### Security Policy Endpoints

#### Get Current Security Policy
```http
GET /api/v1/security-policy
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "data": {
    "id": "policy-123",
    "passwordMinLength": 8,
    "passwordMaxLength": 128,
    "passwordRequireUppercase": true,
    "passwordRequireLowercase": true,
    "passwordRequireNumbers": true,
    "passwordRequireSpecialChars": true,
    "passwordHistoryCount": 5,
    "passwordExpiryDays": 90,
    "passwordExpiryWarningDays": 14,
    "maxFailedAttempts": 5,
    "lockoutDurationMinutes": 30,
    "sessionTimeoutMinutes": 30,
    "sessionMaxConcurrent": 3,
    "mfaRequired": false,
    "ipWhitelist": [],
    "isDefault": true,
    "effectiveFrom": "2024-01-01T00:00:00Z"
  }
}
```

#### Update Security Policy
```http
PUT /api/v1/security-policy
Authorization: Bearer {token}
```

Request:
```json
{
  "passwordMinLength": 10,
  "passwordExpiryDays": 60,
  "maxFailedAttempts": 3,
  "lockoutDurationMinutes": 60,
  "sessionTimeoutMinutes": 20,
  "mfaRequired": true
}
```

Response:
```json
{
  "success": true,
  "data": {
    "id": "policy-124",
    "passwordMinLength": 10,
    "passwordExpiryDays": 60,
    "maxFailedAttempts": 3,
    "lockoutDurationMinutes": 60,
    "sessionTimeoutMinutes": 20,
    "mfaRequired": true,
    "effectiveFrom": "2024-11-28T00:00:00Z"
  }
}
```

### Session Management Endpoints

#### List Active Sessions
```http
GET /api/v1/sessions?status=ACTIVE
Authorization: Bearer {token}
```

Query Parameters:
- `status` (optional): Filter by status (ACTIVE, EXPIRED, INVALIDATED)
- `userId` (optional): Filter by user ID
- `fromDate` (optional): Sessions created after this date
- `toDate` (optional): Sessions created before this date

Response:
```json
{
  "success": true,
  "data": [
    {
      "id": "session-123",
      "userId": "user-123",
      "username": "john.doe",
      "sessionId": "SESS123456",
      "loginAt": "2024-11-27T09:00:00Z",
      "lastActivityAt": "2024-11-27T10:30:00Z",
      "expiresAt": "2024-11-27T17:00:00Z",
      "ipAddress": "192.168.1.100",
      "userAgent": "Mozilla/5.0...",
      "status": "ACTIVE"
    }
  ],
  "meta": {
    "page": 0,
    "size": 20,
    "totalElements": 45,
    "totalPages": 3
  }
}
```

#### Invalidate Session
```http
POST /api/v1/sessions/{sessionId}/invalidate
Authorization: Bearer {token}
```

Response:
```json
{
  "success": true,
  "message": "Session invalidated successfully"
}
```

#### Bulk Invalidate Sessions
```http
POST /api/v1/sessions/invalidate
Authorization: Bearer {token}
```

Request:
```json
{
  "userId": "user-123",
  "reason": "Security policy violation"
}
```

Response:
```json
{
  "success": true,
  "data": {
    "invalidated": 3
  }
}
```

### Application Endpoints (PL & CC)

Permissions: `APPLICATION_PL:*` or `APPLICATION_CC:*` as applicable

#### List Applications (PL)
```http
GET /api/v1/pl/applications?status=Need+Check&page=0&size=20&search=keyword
Authorization: Bearer {token}
```

#### Get Application Detail (PL)
```http
GET /api/v1/pl/applications/{id}
Authorization: Bearer {token}
```

#### Manual Check (PL)
```http
POST /api/v1/pl/applications/{id}/manual-check
Authorization: Bearer {token}
```

#### Run Validation (PL)
```http
POST /api/v1/pl/applications/{id}/validate
Authorization: Bearer {token}
```

#### Forward to Processing/CardWorks (PL)
```http
POST /api/v1/pl/applications/{id}/forward
Authorization: Bearer {token}
```

#### Approve (PL)
```http
POST /api/v1/pl/applications/{id}/approve
Authorization: Bearer {token}
```

#### Reject (PL)
```http
POST /api/v1/pl/applications/{id}/reject
Authorization: Bearer {token}
```

#### Export (PL)
```http
GET /api/v1/pl/applications/export?status=Approved&fromDate=2024-01-01&toDate=2024-12-31
Authorization: Bearer {token}
```

#### Uploads Presign (PL/CC)
```http
POST /api/v1/applications/{type}/{id}/uploads/presign
Authorization: Bearer {token}
Content-Type: application/json

{
  "files": [
    { "filename": "ktp.jpg", "contentType": "image/jpeg" },
    { "filename": "npwp.pdf", "contentType": "application/pdf" }
  ]
}
```

Response:
```json
{
  "success": true,
  "data": [
    { "filename": "ktp.jpg", "key": "apps/pl/123/ktp.jpg", "url": "https://storage/presign...", "expiresIn": 300 },
    { "filename": "npwp.pdf", "key": "apps/pl/123/npwp.pdf", "url": "https://storage/presign...", "expiresIn": 300 }
  ]
}
```

#### Attach Document (PL/CC)
```http
POST /api/v1/applications/{type}/{id}/documents
Authorization: Bearer {token}
Content-Type: application/json

{
  "key": "apps/pl/123/ktp.jpg",
  "type": "KTP",
  "checksum": "base64-sha256"
}
```

Notes:
- Replace `{type}` with `pl` or `cc`
- All CC endpoints mirror PL paths under `/api/v1/cc/...`

### Validation Endpoints

Permissions: `APPLICATION_PL:VALIDATE`, `APPLICATION_CC:VALIDATE`

#### Run Validations
```http
POST /api/v1/validation/run
Authorization: Bearer {token}
Content-Type: application/json

{
  "applicationId": "pl-123",
  "types": ["CIF", "DUKCAPIL", "AML", "BI"]
}
```

#### Get Validation History
```http
GET /api/v1/validation/history?applicationId=pl-123
Authorization: Bearer {token}
```

### Campaign Management Endpoints

Permissions: `CAMPAIGN:*`

#### List Campaign URLs
```http
GET /api/v1/campaigns/urls?page=0&size=20
Authorization: Bearer {token}
```

#### Create Campaign URL
```http
POST /api/v1/campaigns/urls
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "PL-Q4-2025",
  "destination": "https://bankmayapada.co.id/pl/apply",
  "utm": { "source": "ads", "medium": "fb", "campaign": "pl-q4" }
}
```

#### Update Campaign URL
```http
PUT /api/v1/campaigns/urls/{id}
Authorization: Bearer {token}
```

#### Delete Campaign URL
```http
DELETE /api/v1/campaigns/urls/{id}
Authorization: Bearer {token}
```

### Referral Code Endpoints

Permissions: `REFERRAL:*`

#### List Referral Codes
```http
GET /api/v1/referrals?page=0&size=20
Authorization: Bearer {token}
```

#### Create Referral Code
```http
POST /api/v1/referrals
Authorization: Bearer {token}
Content-Type: application/json

{
  "code": "PL-AGENT-001",
  "expiresAt": "2025-12-31T23:59:59Z",
  "quota": 1000
}
```

#### Update Referral Code
```http
PUT /api/v1/referrals/{id}
Authorization: Bearer {token}
```

#### Delete Referral Code
```http
DELETE /api/v1/referrals/{id}
Authorization: Bearer {token}
```

### Product Management Endpoints

Permissions: `PRODUCT_PL:*`, `PRODUCT_CC:*`

#### Credit Card Products
```http
GET /api/v1/products/cc
POST /api/v1/products/cc
GET /api/v1/products/cc/{id}
PUT /api/v1/products/cc/{id}
DELETE /api/v1/products/cc/{id}
Authorization: Bearer {token}
```

#### Personal Loan Products
```http
GET /api/v1/products/pl
POST /api/v1/products/pl
GET /api/v1/products/pl/{id}
PUT /api/v1/products/pl/{id}
DELETE /api/v1/products/pl/{id}
Authorization: Bearer {token}
```

### Whistleblowing Endpoints

Permissions: `WHISTLE:*`

#### List Cases
```http
GET /api/v1/whistle/cases?status=OPEN&page=0&size=20
Authorization: Bearer {token}
```

#### Get Case Detail
```http
GET /api/v1/whistle/cases/{id}
Authorization: Bearer {token}
```

#### Assign Case
```http
POST /api/v1/whistle/cases/{id}/assign
Authorization: Bearer {token}
```

#### Resolve Case
```http
POST /api/v1/whistle/cases/{id}/resolve
Authorization: Bearer {token}
```

#### Reject Case
```http
POST /api/v1/whistle/cases/{id}/reject
Authorization: Bearer {token}
```

### Audit Log Endpoints

Permissions: `AUDIT:VIEW`

#### Search Audit Logs
```http
GET /api/v1/audit/logs?actor=john.doe&from=2024-01-01&to=2024-12-31&page=0&size=20
Authorization: Bearer {token}
```

#### Get Audit Entry
```http
GET /api/v1/audit/logs/{id}
Authorization: Bearer {token}
```

#### Export Audit Logs
```http
GET /api/v1/audit/logs/export?from=2024-01-01&to=2024-12-31
Authorization: Bearer {token}
```

### Notifications Endpoints

Permissions: `SYSTEM:VIEW` or specific notification permission

#### Send Email
```http
POST /api/v1/notifications/email
Authorization: Bearer {token}
Content-Type: application/json

{
  "to": ["user@bankmayapada.co.id"],
  "subject": "Notification",
  "template": "application-approved",
  "variables": { "name": "John" }
}
```

### Public Web Endpoints

Rate-limited; CAPTCHA where applicable; no auth

#### Personal Loan Webform
```http
POST /api/v1/web/pl/applications
GET /api/v1/web/pl/presign
```

#### Credit Card Webform
```http
POST /api/v1/web/cc/applications
GET /api/v1/web/cc/presign
```

#### Whistleblowing (Anonymous)
```http
POST /api/v1/web/whistle/reports
```

#### Rewards (Cek Poin)
```http
POST /api/v1/web/rewards/query
```

### Health and Readiness

Environment-gated

```http
GET /actuator/health
GET /actuator/metrics
GET /actuator/prometheus
```

## Webhooks

The API can send webhook notifications for certain events. Configure webhook URLs in the admin panel.

### Webhook Events

#### User Created
```json
{
  "event": "user.created",
  "timestamp": "2024-11-27T10:30:00Z",
  "data": {
    "userId": "user-123",
    "username": "john.doe",
    "email": "john.doe@bankmayapada.co.id"
  }
}
```

#### User Locked
```json
{
  "event": "user.locked",
  "timestamp": "2024-11-27T10:30:00Z",
  "data": {
    "userId": "user-123",
    "username": "john.doe",
    "reason": "Multiple failed login attempts",
    "lockedUntil": "2024-11-27T11:00:00Z"
  }
}
```

#### Session Expired
```json
{
  "event": "session.expired",
  "timestamp": "2024-11-27T10:30:00Z",
  "data": {
    "sessionId": "session-123",
    "userId": "user-123",
    "username": "john.doe"
  }
}
```

### Webhook Security
All webhooks include a signature header for verification:
```http
X-Webhook-Signature: sha256=abcdef123456...
```

Verify the signature using HMAC-SHA256 with your webhook secret.

## WebSocket Events

For real-time updates, connect to the WebSocket endpoint:
```
wss://api.bankmayapada.co.id/ws
```

### Connection
```javascript
const ws = new WebSocket('wss://api.bankmayapada.co.id/ws');

ws.onopen = () => {
  // Authenticate
  ws.send(JSON.stringify({
    type: 'auth',
    token: 'your-jwt-token'
  }));
};
```

### Events

#### User Status Update
```json
{
  "type": "user.status",
  "data": {
    "userId": "user-123",
    "status": "ONLINE",
    "timestamp": "2024-11-27T10:30:00Z"
  }
}
```

#### Session Invalidated
```json
{
  "type": "session.invalidated",
  "data": {
    "sessionId": "session-123",
    "reason": "Admin action",
    "timestamp": "2024-11-27T10:30:00Z"
  }
}
```

#### Security Alert
```json
{
  "type": "security.alert",
  "data": {
    "level": "WARNING",
    "message": "Unusual login pattern detected",
    "userId": "user-123",
    "timestamp": "2024-11-27T10:30:00Z"
  }
}
```

---

For more information or support, contact the Bank Mayapada Technology Team. 