# Database Migration Structure

This directory contains Flyway database migrations organized by type for better maintainability and clarity.

## Directory Structure

```
db/migration/
├── DDL/                    # Data Definition Language (Table structures)
│   └── V1__create_users_and_security_tables.sql
├── DML/                    # Data Manipulation Language (Data inserts/updates)
│   └── V1__insert_default_security_policy.sql
└── Repeatable/             # Repeatable scripts (Functions, triggers, views)
    └── V1__create_utc_timestamp_functions.sql
```

## Migration Types

### DDL (Data Definition Language)
- **Purpose**: Create, alter, or drop database objects (tables, indexes, constraints)
- **Execution**: Run once in order
- **Examples**: Table creation, index creation, constraint definitions
- **File Naming**: `V{version}__{description}.sql`

### DML (Data Manipulation Language)
- **Purpose**: Insert, update, or delete data
- **Execution**: Run once in order
- **Examples**: Initial data seeding, default values, reference data
- **File Naming**: `V{version}__{description}.sql`

### Repeatable
- **Purpose**: Functions, triggers, views, and other database objects that can be recreated
- **Execution**: Run every time (checksum-based)
- **Examples**: Utility functions, triggers, stored procedures
- **File Naming**: `V{version}__{description}.sql` (but treated as repeatable)

## Migration Order

1. **DDL**: Create table structures first
2. **DML**: Insert initial data after tables exist
3. **Repeatable**: Create functions and triggers last

## UTC Timezone Enforcement

All timestamps are stored in UTC+0 timezone:
- **Database Level**: `SET timezone = 'UTC';`
- **Column Level**: `TIMESTAMPTZ DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')`
- **Trigger Level**: Automatic UTC timestamp enforcement on all tables
- **Function Level**: `ensure_utc_timestamp()` function for consistency

## Security Features

- **Audit Fields**: `created_at`, `created_by`, `updated_at`, `updated_by` on all tables
- **Indexes**: Performance optimization for common queries
- **Foreign Keys**: Referential integrity with proper cascade rules
- **Triggers**: Automatic timestamp updates and user activity tracking

## Best Practices

1. **Versioning**: Use sequential version numbers (V1, V2, V3...)
2. **Descriptions**: Clear, concise descriptions in filenames
3. **Idempotency**: Scripts should be safe to run multiple times
4. **Rollback**: Consider rollback scenarios for production deployments
5. **Testing**: Test migrations in development before production

## Authentication Flow

The BIOMEDILAB API follows a secure two-step authentication process:

### Step 1: Login
- **Endpoint**: `POST /api/v1/auth/login`
- **Process**: 
  1. User submits credentials
  2. BIOMEDILAB API authenticates against LDAP
  3. If successful, creates local user record
  4. Returns JWT tokens (access + refresh) only
  5. **NO user information returned**

### Step 2: Get User Profile
- **Endpoint**: `POST /api/v1/auth/me`
- **Process**:
  1. Client uses access token from login
  2. BIOMEDILAB API validates token
  3. Returns complete user profile information
  4. Updates user's last activity timestamp

### Security Benefits
- **Separation of Concerns**: Authentication vs. Profile retrieval
- **Token Validation**: Ensures valid session before profile access
- **Activity Tracking**: Monitors user engagement
- **LDAP Integration**: Centralized authentication with local user management
- **JWT Security**: Stateless, secure token-based authentication

### Client Implementation
```javascript
// 1. Login to get tokens
const loginResponse = await fetch('/api/v1/auth/login', {
  method: 'POST',
  body: JSON.stringify({ username, password })
});
const { accessToken, refreshToken } = await loginResponse.json();

// 2. Get user profile using token
const profileResponse = await fetch('/api/v1/auth/me', {
  method: 'POST',
  headers: { 'Authorization': `Bearer ${accessToken}` },
  body: JSON.stringify(accessToken)
});
const userProfile = await profileResponse.json();
```

This approach ensures maximum security by separating authentication from profile access and requiring valid tokens for sensitive operations. 