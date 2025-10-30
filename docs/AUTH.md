# Authentication – Architecture and Flow

This document explains the complete authentication flow implemented under `gateway/src/main/java/com/biomedilab/gateway/auth/**`, aligned with project rules (clean architecture, unified endpoints, standardized responses, strong security).

## High-level
- Single login endpoint: `POST /api/v1/auth/login` (formLogin).
- Unified surface for superadmin and regular users; superadmin is enforced via roles (no separate endpoints).
- Stateless JWT for APIs; CSRF enabled only on the login chain.
- Standardized responses via `ResponseService` and `ApiResponse<T>`.
- Errors as `BusinessException` with `AuthErrorCode`.

## Security filter chains (order and purpose)
1) Login chain (Order 1)
   - Matcher: `/api/v1/auth/login`, `/api/v1/auth/regular/**`
   - CSRF: enabled (CookieCsrfTokenRepository)
   - Session: IF_REQUIRED (for form POST only)
   - Auth: `formLogin()` with success/failure handlers
   - Allows unauthenticated access to `/api/v1/auth/login`

2) Admin/Users/RBAC (Order 2)
   - Matcher: `/api/v1/admin/**`, `/api/v1/users/**`, `/api/v1/rbac/**`
   - Stateless JWT; CSRF disabled
   - Dynamic RBAC enforced in controllers via `@PreAuthorize("hasPermission(...)")`

3) BIOMEDILAB API (Order 3)
   - Matcher: `/api/v1/biomedilab/**`
   - Stateless JWT; CSRF disabled

4) Default (Order 4)
   - Matcher: `/**`
   - Stateless JWT; CSRF disabled

All chains apply common CORS/security headers and standardized access-denied/unauthorized responses via `ResponseService`.

## Login flow
- Request: `POST /api/v1/auth/login` with `username` and `password`.
- Spring Security `formLogin()` delegates to `BiomedilabAuthenticationProvider` (DaoAuthenticationProvider-based) to authenticate.
- On success:
  - `RegularUserSuccessHandler` performs audit and forwards to `/api/v1/users/me` (unified “current user” endpoint).
- On failure:
  - Standardized error is returned by Spring Security’s exception handling (JSON `ApiResponse` body).

### BiomedilabAuthenticationProvider
Located at `auth/config/BiomedilabAuthenticationProvider.java`.
- Delegates password checks to DaoAuthenticationProvider (matches against configured `PasswordEncoder`).
- Loads `UserDetails` via `customUserDetailsService`.
- Validates local user account status before allowing authentication:
  - Locked, inactive, failed-attempt thresholds (from `SecurityPolicy`), idle threshold information.
- Uses `SecurityPolicyRepository.findDefaultPolicy()` (fallback values when none configured).

## After login – session and tokens
- For UI login (formLogin), the success handler forwards to `/api/v1/users/me` so the client can fetch the profile.
- For API calls, JWT is required on protected endpoints.

### JWT service
Located at `auth/service/JwtService.java`.
- Access token generation: `generateAccessToken(username, userType, clientIp)`
- Refresh token generation: `generateRefreshToken(username, userType, clientIp)`
- Minimal claims (issuer/audience/subject with prefix + `userType`, `tokenType`, and `username` for compatibility).
- Token validation (issuer/audience/exp/type), blacklist support via Redis.
- Utilities: `extractUsername`, `extractUserType`, `isTokenExpired`, `getTokenExpiration`, `blacklistToken`.

## Public auth endpoints
`AuthenticationController` (unified surface):
- `POST /api/v1/auth/login` – handled by formLogin (controller method only documents the contract)
- `POST /api/v1/auth/refresh` – refresh access token using refresh token
- `POST /api/v1/auth/logout` – blacklist the presented bearer token
- `POST /api/v1/auth/change-password` – superadmin only (`@PreAuthorize("hasRole('SUPERADMIN')")`)
- `GET /api/v1/auth/health` – simple health response for auth

All controller responses use `ResponseService` → `ApiResponse<T>`. No ternaries or per-method try/catch; failures propagate as `BusinessException` with `AuthErrorCode`.

## Service layer (contract and behavior)
`AuthenticationService` returns DTOs and throws `BusinessException`:
- `AuthenticationResult authenticateUser(...)` – routes by user type
- `AuthenticationResult refreshAccessToken(refreshToken)` – validates token and issues a new access token
- `void logout(token, username)` – blacklists presented token (no-op if missing)
- `void changeSuperadminPassword(...)` – requires superadmin; validates policy and updates password
- `PasswordResetResult resetUserPassword(username, resetBy)` – admin-only reset (placeholder implementation)
- `SecurityPolicy getSecurityPolicy(isSuperadmin)` – loads active policy or provides defaults
- `AccountValidationResult validateSuperadminAccount(superadmin)` – checks account posture

Implementation: `AuthenticationServiceImpl`.
- Throws `BusinessException(message, AuthErrorCode, HttpStatus)` for business failures:
  - `INVALID_CREDENTIALS`, `ACCOUNT_INACTIVE`, `ACCOUNT_LOCKED`, `PASSWORD_CHANGE_REQUIRED`, `TOKEN_INVALID`, `TOKEN_EXPIRED`, `TOKEN_BLACKLISTED`, `RATE_LIMITED`, `LDAP_ERROR`, `INTERNAL_ERROR`, etc.
- Records metrics and threat events (auth success/failure/blocked, suspicious IP, expired/blacklisted tokens).
- Resets/updates user account counters (failed attempts, last login/activity) appropriately.

## Repositories
- `UserRepository` – local users (existsByUsername, findByUsername, lock/unlock, failed attempts, last login, etc.)
- `SuperadminUserRepository` – superadmin store (used in service logic)
- `SecurityPolicyRepository` – loads security policies; controller/services consume typed entities

All repositories use typed queries and projections; avoid `Object[]`. Where listing/filtering is needed, use `JpaSpecificationExecutor`.

## Specification builders (filtering)
- `auth/specification/SecurityPolicySpecificationBuilder` enables `CriteriaParam Criteria + Pageable` filtering for security policies.
- Pattern matches RBAC/UserManagement: single `GET` list endpoint takes `Criteria` + `Pageable`, controller builds a `Specification` via the builder and delegates to service.

## CSRF policy
- Enabled on the login chain only (CookieCsrfTokenRepository).
- Disabled for stateless JWT resource chains.
- Stronger CSRF token repository can be wired for privileged logins if required.

## Standardized error responses (security handlers)
- Unauthorized and access-denied responses are serialized using `ResponseService` to match global `ApiResponse` format across all chains.

## Current endpoints summary
```text
POST   /api/v1/auth/login            # formLogin (spring security), CSRF-protected
POST   /api/v1/auth/refresh          # returns AuthenticationResult
POST   /api/v1/auth/logout           # blacklists bearer token
POST   /api/v1/auth/change-password  # superadmin only
GET    /api/v1/auth/health           # health for auth
GET    /api/v1/users/me              # current user profile (post-login)
```

## Cleanups applied
- Removed superadmin-specific filter chain and handlers (unified login endpoint).
- Replaced ad-hoc JSON responses in security exception handlers with `ResponseService` outputs.
- Eliminated fully-qualified types in code; imports are explicit and grouped.
- Auth service/controller now return DTOs and throw `BusinessException` (no `ApiResponse` in service interface).

## Notes
- Tests should exercise both superadmin and regular flows via the unified login and role-based guards.
- For additional listings (e.g., policies), follow the SpecificationBuilder + Criteria pattern (as in RBAC/UserManagement).
