## Technical Solution Design (TSD) — BOT API (Gateway Platform)

Version: 1.2
Owner: Platform Security Team
Status: For Security/Architecture Review (ready for SIT)
Classification: Confidential — Internal Bank Use Only

### 1. Executive Summary
BOT API is the secure gateway for Bank Mayapada’s Back Office Tools (BOT) and public Webform. It enforces authentication, authorization, dynamic RBAC, and operational controls for managing customer applications (Personal Loan, Credit Card), Whistleblowing reports, content/product configuration, and observability. Built on Spring Boot 3.3.x with strict Clean Architecture, it aligns to the bank’s enterprise security, auditability, and compliance standards.

### 2. Scope, Goals, Non-Goals
- Goals
  - Strong auth (JWT) and method-level RBAC with SUPERADMIN control plane
  - Menu-level access aligned to permissions and HTTP methods
  - Audit, metrics, health checks, and tracing readiness
  - Consistent API contract (ApiResponse), clean error handling
  - Deterministic deploys via Gradle, GitLab CI, Docker, Flyway
- Non-Goals
  - Frontend UX (handled by Web BOT and Webform repos)
  - Self-registration; only admin-managed user onboarding
  - Complex orchestration (future: Core workflows, async saga patterns)

### 3. Stakeholders & Roles
- Superadmin: unrestricted backend operations; isolated auth source; auditable
- Security Admin: RBAC, policy, session and audit visibility
- Reviewer/Checker/Approver: application lifecycle operations
- Campaign Manager: campaign URLs, referral codes, product catalogs
- Operator/SRE: observability, health metrics, operational checks
- Customer (PRD web): submits PL/CC applications, rewards query, whistleblowing

### 4. High-level Architecture
```mermaid
graph TD
A["Customer Webform (Next.js)"] -->|"Public APIs"| GW["BOT API (Gateway)"]
B["Admin Console (Web BOT)"] -->|"JWT"| GW
GW --> CORE["Core Services"]
GW --> DB["PostgreSQL (Gateway DB)"]
GW -.->|"Rate limit / Sessions"| REDIS["Redis"]
CORE --> CW["CardWorks"]
CORE --> BANK["Bank Systems (CIF/DUKCAPIL/AML/BI)"]
GW --> AUD["Audit Publisher"]
AUD --> UTIL["Utility Service (Audit Listener, Email)"]
UTIL --> UDB["PostgreSQL (Utility DB)"]
GW --> OBS["Actuator / Prometheus"]
```

### 5. Gateway Component Topology
```mermaid
graph LR
GW["Gateway Service"]
AC["AuthenticationController"] --> AS["AuthenticationService"]
RC["RbacController"] --> RS["RbacService"]
UPC["UserProfileController"] --> UMS["UserManagementService"]
SF["Security Filters"] --> PE["PermissionEvaluator"]
PE --> RS
AS --> UR["UserRepository"]
RS --> RR["RoleRepository"]
RS --> PR["PermissionRepository"]
UMS --> USR["UserSessionRepository"]
GW --> DB[("PostgreSQL - Gateway DB")]
GW -.-> REDIS[("Redis - Rate limit / Blacklist")]
GW --> CORE["Core Services (PL/CC/Whistle/Rewards)"]
```

### 6. Domain Model (Class Diagram)
```mermaid
classDiagram
class User {
  +Long id
  +String username
  +String email
  +UserStatus status
  +String userType
}
class SuperadminUser {
  +Long id
  +String username
  +String passwordHash
}
class Role {
  +Long id
  +String name
  +boolean systemRole
  +boolean active
}
class Permission {
  +Long id
  +String resource
  +String action
  +String httpMethod
  +String pathPattern
}
class UserRole {
  +Long userId
  +Long roleId
  +boolean active
}
class RolePermission {
  +Long roleId
  +Long permissionId
  +boolean active
}
class SecurityPolicy {
  +Long id
}
class UserSession {
  +Long id
  +Long userId
  +String accessToken
  +Instant expiresAt
  +String clientIp
  +String userAgent
}
User "1" -- "*" UserRole : assigns
Role "1" -- "*" UserRole : assigned to
Role "1" -- "*" RolePermission : has
Permission "1" -- "*" RolePermission : granted by

class AuthenticationService
class AuthenticationServiceImpl
AuthenticationService <|.. AuthenticationServiceImpl
AuthenticationServiceImpl --> User

class RbacService
class RbacServiceImpl
RbacService <|.. RbacServiceImpl
RbacServiceImpl --> Role
RbacServiceImpl --> Permission

class UserManagementService
class UserManagementServiceImpl
UserManagementService <|.. UserManagementServiceImpl
UserManagementServiceImpl --> UserSession

class PermissionEvaluator
PermissionEvaluator --> RbacService
```

### 7. Security Design
- Authentication: OAuth2 Resource Server with JWT; issuer must be URL (dev/test: http://localhost:8080); refresh/logout with token blacklist (Redis/DB by env)
- Authorization: `@PreAuthorize("hasPermission('RESOURCE','ACTION')")`; SUPERADMIN global bypass via custom PermissionEvaluator
- Sessions/CSRF: custom cookie names, domain validation; different CSRF strengths by user type
- Headers: HSTS, CSP, X-Frame-Options, X-Content-Type-Options, X-XSS-Protection
- Rate Limit/Threat Detection: Redis-backed; fail-open with alerts on outage
- Logging & Privacy: correlation IDs; IP/domain capture; PII masking; no stack traces in responses

### 8. Configuration & Profiles
- dev: `security.require-https=false`, symmetric JWT key, Redis optional
- test: H2, `spring.session.store-type=none`, `spring.cache.type=none`, disable PG-only init
- stage/prod: HTTPS enforced, Postgres, Redis enabled; secrets via env/KMS
- Key properties: `jwt.issuer`, datasource, Redis, actuator exposure, `security.require-https`

### 9. Database & Migrations (Flyway)
- DDL/DML versions
  - V1: users, base security
  - V2: RBAC (roles, permissions, role_permissions, user_roles), menus
  - V3: superadmin + iterative schema updates (users/policies/sessions/menus)
- Repeatable: UTC timestamp functions
- Principles: forward-only, checksum validation, idempotent seeds, indexed FKs

### 10. RBAC Permission Model
- Pattern: `hasPermission('RESOURCE','ACTION')`
- Resources (non-exhaustive): ROLE, PERMISSION, USER, USER_ROLE, SECURITY_POLICY, SESSION, AUDIT, APPLICATION_PL, APPLICATION_CC, PRODUCT_PL, PRODUCT_CC, CAMPAIGN, REFERRAL, WHISTLE, OBSERVABILITY, SYSTEM
- Actions: VIEW, CREATE, UPDATE, DELETE, ASSIGN, REMOVE, TERMINATE; Apps also VALIDATE, MANUAL_CHECK, FORWARD, APPROVE, REJECT, EXPORT
- SUPERADMIN: evaluator grants true on any permission

### 11. Menu Taxonomy & Mapping

#### 11.1 BOT Console (Admin)
- Dashboard
  - GET /api/v1/dashboard/kpis — SYSTEM:VIEW
  - GET /api/v1/dashboard/transactions — SYSTEM:VIEW
  - GET /api/v1/dashboard/transactions/export — SYSTEM:VIEW

- Personal Loan Applications (APPLICATION_PL)
  - GET /api/v1/pl/applications — VIEW
  - GET /api/v1/pl/applications/{id} — VIEW
  - POST /api/v1/pl/applications/{id}/manual-check — MANUAL_CHECK
  - POST /api/v1/pl/applications/{id}/validate — VALIDATE
  - POST /api/v1/pl/applications/{id}/forward — FORWARD
  - POST /api/v1/pl/applications/{id}/approve — APPROVE
  - POST /api/v1/pl/applications/{id}/reject — REJECT
  - GET /api/v1/pl/applications/export — EXPORT

- Credit Card Applications (APPLICATION_CC)
  - Same endpoints/actions as PL

- Whistleblowing System (WHISTLE)
  - GET /api/v1/whistle/cases — VIEW
  - GET /api/v1/whistle/cases/{id} — VIEW
  - POST /api/v1/whistle/cases/{id}/assign — ASSIGN
  - POST /api/v1/whistle/cases/{id}/resolve — RESOLVE
  - POST /api/v1/whistle/cases/{id}/reject — REJECT

- User Management (USER)
  - GET /api/v1/users — VIEW
  - POST /api/v1/users/ldap/preview — CREATE
  - POST /api/v1/users/ldap/create — CREATE
  - PUT /api/v1/users/{id} — UPDATE
  - POST /api/v1/users/{id}/activate — ACTIVATE
  - POST /api/v1/users/{id}/deactivate — DEACTIVATE
  - POST /api/v1/users/{id}/lock — LOCK

- Roles Management (ROLE, PERMISSION, USER_ROLE)
  - GET/POST /api/v1/rbac/roles — VIEW/CREATE
  - GET/PUT/DELETE /api/v1/rbac/roles/{id} — VIEW/UPDATE/DELETE
  - GET /api/v1/rbac/permissions — PERMISSION:VIEW
  - GET /api/v1/rbac/users/{userId}/roles — USER_ROLE:VIEW
  - POST /api/v1/rbac/users/{userId}/roles — USER_ROLE:ASSIGN
  - DELETE /api/v1/rbac/users/{userId}/roles/{roleId} — USER_ROLE:REMOVE

- Product Configuration (PRODUCT_CC / PRODUCT_PL)
  - CC: GET/POST /api/v1/products/cc; GET/PUT/DELETE /api/v1/products/cc/{id}
  - PL: GET/POST /api/v1/products/pl; GET/PUT/DELETE /api/v1/products/pl/{id}

- Campaign URLs (CAMPAIGN)
  - GET /api/v1/campaigns/urls — VIEW
  - POST /api/v1/campaigns/urls — CREATE
  - PUT /api/v1/campaigns/urls/{id} — UPDATE
  - DELETE /api/v1/campaigns/urls/{id} — DELETE

- Referral Codes (REFERRAL)
  - GET /api/v1/referrals — VIEW
  - POST /api/v1/referrals — CREATE
  - PUT /api/v1/referrals/{id} — UPDATE
  - DELETE /api/v1/referrals/{id} — DELETE

- Activity Logs (AUDIT)
  - GET /api/v1/audit/logs — VIEW
  - GET /api/v1/audit/logs/export — VIEW

- My Account
  - GET /api/v1/user/me — AUTHENTICATED

- Observability (OBSERVABILITY/SYSTEM)
  - GET /actuator/health, /metrics, /prometheus (env gated)

#### 11.2 Customer Web (Public Microsite)
- Landing — static/catalog content
- Personal Loan Webform
  - POST /api/v1/web/pl/applications
  - GET /api/v1/web/pl/presign
- Credit Card Webform
  - POST /api/v1/web/cc/applications
  - GET /api/v1/web/cc/presign
- Whistleblowing (anonymous)
  - POST /api/v1/web/whistle/reports
- Rewards (Cek Poin)
  - POST /api/v1/web/rewards/query { phone, last4 }

#### 11.3 BOT Console Menu Catalog (Tree)
- Dashboard (/dashboard)
  - KPI Cards, Composition Charts, Status Charts, Recent Transactions, CSV Export
- Applications
  - Personal Loan Applications (/applications/pl)
    - Tabs: Need Check, In Revision, Ready to Review, In Data Validation, Ready to Sent, In Review, Approved, Rejected
    - Detail: Step tabs, document and data validation, manual check, forward, approve/reject
  - Credit Card Applications (/applications/cc)
    - Tabs: Need Check, In Revision, Ready to Review, In Data Validation, Ready to Sent, In Review, Approved, Rejected
    - Detail: Card selection, uploads, personal/employment data, additional card, validations
- Compliance
  - Whistleblowing Cases (/compliance/whistle)
    - List, detail, assign, resolve, reject
- Management
  - User Management (/management/users) [Superadmin only]
  - Roles Management (/management/roles) [Superadmin only]
- Marketing
  - Referral Codes (/marketing/referrals)
  - Campaign URLs (/marketing/campaign-urls)
- Configuration
  - Product Configuration (/config/products)
    - Credit Card products
    - Personal Loan products
  - Custom Forms (/config/forms)
- Monitoring & Audit
  - Activity Logs (/audit/logs)
  - Observability (/observability) — Actuator/Prometheus (env-gated)
- Account
  - My Account (/account/me)
- Help
  - Contact Us (mailto:support@sobatbisnis.com)

Permissions (minimum to see/act):
- Dashboard: SYSTEM:VIEW or OBSERVABILITY:VIEW
- PL/CC Applications: APPLICATION_PL/*, APPLICATION_CC/* (VIEW, MANUAL_CHECK, VALIDATE, FORWARD, APPROVE, REJECT, EXPORT)
- Whistleblowing: WHISTLE:VIEW/ASSIGN/RESOLVE/REJECT
- Users: USER:VIEW/CREATE/UPDATE/ACTIVATE/DEACTIVATE/LOCK
- Roles: ROLE:VIEW/CREATE/UPDATE/DELETE; PERMISSION:VIEW; USER_ROLE:VIEW/ASSIGN/REMOVE
- Products: PRODUCT_CC:* and PRODUCT_PL:*
- Campaign URLs: CAMPAIGN:*
- Referrals: REFERRAL:*
- Audit: AUDIT:VIEW
- Observability/System: OBSERVABILITY:VIEW, SYSTEM:VIEW
- SUPERADMIN bypasses all via PermissionEvaluator

#### 11.4 Customer Web Menu Catalog (Entry Points)
- Home (/)
  - Tiles/links to products and services
  - SEO content, FAQs, contact info
- Apply Personal Loan (/pl)
  - Entry: /pl/apply (mobile-first)
  - Steps (high-level): Domicile → Requirements → Form (uploads, personal, employment, contacts) → Review → Submit
- Apply Credit Card (/cc)
  - Entry: /cc/apply (mobile-first, QR from desktop)
  - Steps (high-level): Domicile → Comparison & Selection → Uploads → Personal → Employment → Emergency → Additional Card (optional) → Other Facility (optional) → Review → Submit
- Whistleblowing (/whistle)
  - Entry: anonymous report form
  - Fields: reporter identity (required), violation type, subject, chronology, location/date, amount (optional), evidence upload, CAPTCHA
- Cek Poin Rewards (/rewards)
  - Entry: phone + last 4 digits; decrypt-on-client; no storage/logging of card data
- Optional (content-only)
  - FAQ (/faq)
  - Contact (/contact)

Notes:
- All public endpoints are rate-limited and protected (e.g., CAPTCHA where applicable)
- Webform file uploads are AV-checked and validated; OCR/liveness in Core as roadmap
- Landing content and product catalogs are read-only and managed via BOT Product Configuration

### 12. Sequence Diagrams

Login + Refresh:
```mermaid
sequenceDiagram
participant W as Web BOT
participant GW as Gateway
participant AS as AuthenticationService
participant R as Redis
participant DB as Gateway DB
W->>GW: POST /api/v1/auth/login
GW->>AS: authenticate(username,password)
AS->>R: throttle/check counters
AS->>DB: find user/superadmin
AS-->>GW: AuthenticationResult (access,refresh)
GW-->>W: 200 ApiResponse
W->>GW: POST /api/v1/auth/refresh
GW->>AS: refreshAccessToken(refreshToken)
AS-->>GW: AuthenticationResult (new access)
GW-->>W: 200 ApiResponse
```

RBAC Permission Evaluation:
```mermaid
sequenceDiagram
participant W as Web BOT
participant GW as Gateway
participant PE as PermissionEvaluator
participant RS as RbacService
participant RB as RBAC DB
W->>GW: GET /api/v1/rbac/roles
GW->>PE: hasPermission("ROLE","VIEW")
alt SUPERADMIN principal
PE-->>GW: grant
else Non-superadmin
PE->>RS: evaluate(user, resource, action)
RS->>RB: query role/permission links
RB-->>RS: result
RS-->>PE: decision
PE-->>GW: grant/deny
end
GW-->>W: 200 or 403
```

Rewards Query (Public):
```mermaid
sequenceDiagram
participant C as Customer Web
participant GW as Gateway
participant CORE as Core Service
participant DW as DW010 Loader
C->>GW: POST /api/v1/web/rewards/query {phone,last4}
GW->>CORE: resolve account (encrypted)
CORE->>DW: read rewards master
DW-->>CORE: account reward data
CORE-->>GW: points {available,expiring,expiryDate}
GW-->>C: ApiResponse
```

### 13. Observability & Audit
- Metrics: auth success/failure, rate-limit triggers, Redis fallbacks, JVM, HTTP server
- Health: DB, Redis, auth modules, security policies
- Audit: gateway publisher → utility consumer → audit DB
- Logging: correlationId, masked PII, client IP/domain, UA
- Tracing: OTEL-ready, enable per env

### 14. Performance & Capacity
- Targets: p95 auth < 150ms; RBAC lists < 250ms; exports streaming
- Scale: stateless gateway; Hikari pool per instance; Redis timeouts with backoff; paginate heavy lists
- Rate Limit: strict on login and public web endpoints; moderate on mutating admin endpoints

### 15. CI/CD & Delivery
- GitLab CI: lint → build → test → coverage → package
- Docker per module; docker-compose for local
- Promotion: Dev → SIT/UAT → Prod; Flyway validate on startup
- Rollout: canary; observe SLOs; rollback on error or migration failure

### 16. Testing & Coverage
- Unit: services, controllers, security utils, converters
- Integration: security filters, permission evaluator, RBAC and auth flows
- DB: Flyway validate/migrate; H2 for unit, PG optional in pipeline
- Coverage: Jacoco — `gateway/build/reports/jacoco/test/html/index.html`

### 17. Failure Modes & Mitigations
- Redis down: fail-open for rate-limit/threat detection; alert with metrics
- JWT misconfig: fail-fast; explicit health validation and logs
- LazyInitialization: transactional reads; targeted repository fetches
- Migration failure: stop rollout; revert deployment; restore snapshot; fix + re-run

### 18. Data Privacy & Retention
- Mask PII in logs; never log tokens or secrets
- Rewards: no card data persisted/logged; decrypt only on client
- Audit retention per compliance policy (configurable)
- TLS in transit; at-rest per infra; field-level encryption utils available

### 19. Acceptance Criteria
- SUPERADMIN bypass works on all hasPermission checks
- Non-superadmin fully governed by RBAC
- JWT login/refresh/logout verified; issuer URL enforced
- `/api/v1/user/me` returns enriched profile
- Flyway migrations clean; app boots without config exceptions
- Actuator exposure aligned to env policy
- Unit/integration tests passing; coverage reported

### 20. Risks & Mitigations
- Over-permissive SUPERADMIN: isolate auth source; strict audit; limited assignment
- Config drift: CI variables; startup validators; env parity checks
- DB contention: indexing, tuned queries, read replicas for heavy reads
- Redis flapping: timeouts, backoff, clear alerts; fail-open posture documented

### 21. Operational Runbook (Summary)
- Start (dev): `SPRING_PROFILES_ACTIVE=dev ./gradlew :gateway:bootRun` or `docker compose up -d`
- Health: `/actuator/health` and metrics
- Common Issues: 403 superadmin (evaluator/claims), issuer decode error (URL-form issuer), Redis outage (degrade + alert)
- Backup/Restore: daily snapshot; restore before re-running failed migrations

### 22. Configuration & Env Vars
- JWT: `JWT_ISSUER`, `JWT_SECRET` or keystore settings
- DB: `DB_URL`, `DB_USER`, `DB_PASSWORD`, pool sizes
- Redis: `REDIS_URL`, `REDIS_SSL`, timeouts
- Security: `SECURITY_REQUIRE_HTTPS=true|false`
- Spring: `SPRING_PROFILES_ACTIVE=dev|test|stag|prod`

### 23. Traceability to Requirements
- Menus mirror BOT doc: dashboard, PL/CC apps lifecycle, whistle, RBAC, users, campaign/referral, product config, activity logs, my account
- Public microsite reflects PRD doc: landing, PL, CC, whistle, rewards
- Dynamic RBAC with menu/HTTP method granularity; SUPERADMIN bypass; audit, security headers, rate limiting, health checks, metrics

### 24. Open Questions
- CAPTCHA provider for public endpoints (web forms, whistle, rewards)
- PRODUCT catalog schema finalization for web consumption
- Operator access scope for observability in prod
- KMS/HSM timeline for JWT keys in prod

### 25. Future Enhancements
- OTEL exporter and dashboards
- Fine-grained per-role/API rate limits
- Admin UI for RBAC management
- Permission cache with invalidation
- Secrets rotation automation via KMS

### 26. References
- `docs/API_DOCUMENTATION.md`, `docs/SECURITY_GUIDE.md`, `docs/TECHNICAL_DOCUMENTATION.md`, `docs/PERFORMANCE_GUIDE.md`, `docs/TESTING_SECURITY.md`
- Postman collection: `docs/postman/BOT_API_POSTMAN_COLLECTION.json` 

### 27. Use Case Diagram
```mermaid
graph LR
SU["Superadmin"]
SA["Security Admin"]
REV["Reviewer/Checker"]
APP["Approver"]
CM["Campaign Manager"]
OP["Operator/SRE"]
CUS["Customer"]

UC1["Manage Roles"]
UC2["Manage Users (LDAP-assisted)"]
UC3["View Dashboard KPIs"]
UC4["Process PL Applications"]
UC5["Process CC Applications"]
UC6["Manage Campaign URLs"]
UC7["Manage Referral Codes"]
UC8["Configure Products (PL/CC)"]
UC9["View Audit Logs"]
UC10["View Observability (Actuator/Prom)"]
UC11["Submit PL/CC Application"]
UC12["Submit Whistle Report"]
UC13["Check Rewards"]

SU --> UC1
SU --> UC2
SU --> UC3
SU --> UC4
SU --> UC5
SU --> UC6
SU --> UC7
SU --> UC8
SU --> UC9
SU --> UC10
SA --> UC1
SA --> UC2
SA --> UC9
SA --> UC10
REV --> UC4
APP --> UC4
REV --> UC5
APP --> UC5
CM --> UC6
CM --> UC7
CM --> UC8
OP --> UC10
CUS --> UC11
CUS --> UC12
CUS --> UC13
```

### 28. Technical Stack & Standards
- Platform: Java 21, Spring Boot 3.3.x, Spring Security, Spring Data JPA, Flyway, Lombok
- Build/CI: Gradle, GitLab CI, Docker; JaCoCo for coverage
- Data: PostgreSQL (prod/stage), H2 (test), Redis (sessions/rate-limit/blacklist)
- Observability: Actuator, Micrometer (Prometheus), correlation IDs; OTEL-ready
- Messaging/Utility: RabbitMQ (audit/notifications)
- Code quality: Checkstyle, PMD rules; no wildcard imports; SOLID; ≤300 LOC/file, ≤200 LOC/method
- Architecture: Clean Architecture; controller → service (interfaces) → repository; DTO mapping; no native queries if JPA suffices
- Config: Profiles per env; no `spring.profiles.active` in profile files; secrets via env/KMS
- Error handling: centralized `@ControllerAdvice`; `ApiResponse<T>` contract; no stack traces in responses

### 29. Security — Threat Model & Controls
- Threats (STRIDE overview)
  - Spoofing: JWT forgery, session hijack → JWT signature validation, HTTPS, secure cookies, domain validation
  - Tampering: Request/response manipulation → HTTPS, integrity via JWT, input validation, CSRF for form flows
  - Repudiation: Denial of actions → Immutable audit logs with correlation IDs; user, IP, UA captured
  - Information Disclosure: PII leakage → PII masking/logging policy; least-privilege DB roles; DTO whitelisting
  - DoS: brute-force/rate abuse → Redis rate limiting; IP throttling; login lockouts; circuit-breaker (future)
  - Elevation of Privilege: bypass RBAC → `hasPermission` everywhere; SUPERADMIN isolated; PermissionEvaluator tested
- Controls Mapping
  - AuthN: OAuth2 Resource Server JWT; issuer URL; rotation/keystore roadmap
  - AuthZ: Method-level RBAC; SUPERADMIN bypass in evaluator; menu-to-permission mapping
  - Session/CSRF: custom cookie names; CSRF strength per user type; domain validation
  - Transport: `security.require-https=true` in non-dev; HSTS
  - Headers: CSP, X-Frame-Options, X-Content-Type-Options, X-XSS-Protection
  - Secrets: env/KMS; no hardcoding; rotation SOP
  - Audit: append-only audit DB; publisher/consumer decoupling; export with filters
  - Data: UTC timestamps; encryption helpers available in `common`

### 30. Performance & SLOs
- SLOs
  - Auth endpoints p95 < 150ms; RBAC lists p95 < 250ms; public queries p95 < 500ms
  - Availability ≥ 99.9%; error rate < 1% rolling 5 min; timeout budget ≤ 0.5%
- Capacity (initial)
  - 100 RPS sustained; 300 RPS peak; DB ≤ 20 TPS write, ≤ 150 TPS read per instance
- Test Plan
  - Load: 1x–3x expected RPS; soak test 2h
  - Stress: step to saturation; observe queueing/backoffs
  - Profiling: flame graphs for hot paths; Hikari pool sizing; Redis latency alarms
- Optimization
  - Pagination for heavy lists; targeted repository fetches; memoization/caching roadmap for permissions

### 31. DR / BCP
- Backups: daily snapshot of Gateway/Core/Utility DBs; tested restore procedures
- RTO/RPO (initial): RTO 2h, RPO 15m (configurable with infra)
- Failover: single-instance baseline; HA roadmap; documented manual failover steps
- Artifacts: versioned Docker images; immutable releases; rollback plan

### 32. Access Control Matrix (Summary)
- ROLE: VIEW/CREATE/UPDATE/DELETE → roles endpoints
- PERMISSION: VIEW → permissions list
- USER: VIEW/CREATE/UPDATE/ACTIVATE/DEACTIVATE/LOCK → user mgmt
- USER_ROLE: VIEW/ASSIGN/REMOVE → assignments
- APPLICATION_PL/CC: VIEW/MANUAL_CHECK/VALIDATE/FORWARD/APPROVE/REJECT/EXPORT
- WHISTLE: VIEW/ASSIGN/RESOLVE/REJECT
- PRODUCT_PL/CC, CAMPAIGN, REFERRAL: VIEW/CREATE/UPDATE/DELETE
- SECURITY_POLICY: VIEW/UPDATE; SESSION: VIEW/TERMINATE; AUDIT: VIEW; OBSERVABILITY,SYSTEM: VIEW
- SUPERADMIN: global allow via evaluator

### 33. API Versioning & Change Management
- Versioning: `/api/v1/...`; backward-compatible changes preferred; additive evolution
- Deprecation: mark in OpenAPI; minimum 1 release overlap; provide migration notes
- Change control: MR with security review for auth/RBAC changes; conventional commits; release notes per deployment

### 34. Incident Response & Monitoring
- Alerts: 5xx rate, auth failure spikes, Redis outage, DB pool saturation, latency SLO breaches
- Runbooks: per alert with triage steps; correlation ID-driven tracing; feature flags for rapid mitigation (roadmap)

### 35. Compliance & Audits
- Policies: data privacy, PII masking, retention (audit ≥ 12 months configurable)
- Reviews: regular pen-test/VA schedule; Checkstyle/PMD gates in CI; traceable changes

### 36. Glossary
- BOT: Back Office Tools (admin console)
- PRD: Public customer webform (microsite)
- RBAC: Role-Based Access Control
- SLO/SLA: Service Level Objective/Agreement
- RTO/RPO: Recovery Time Objective/Point
- DW010: Rewards file source 

### 37. Appendix — Per-Menu Diagrams

#### 37.1 BOT — Personal Loan Applications
Use Case (PL Ops):
```mermaid
graph LR
REV[Checker] --> UC1[View PL List]
REV --> UC2[Manual Check]
APP[Approver] --> UC3[Validate & Forward]
APP --> UC4[Approve/Reject]
SA[Security Admin] --> UC5[Export PL Transactions]
```

Sequence (View → Manual Check → Approve):
```mermaid
sequenceDiagram
participant U as Checker/Approver
participant GW as Gateway
participant PE as PermissionEvaluator
participant CORE as Core (PL)
U->>GW: GET /api/v1/pl/applications?status=Need+Check
GW->>PE: hasPermission("APPLICATION_PL","VIEW")
PE-->>GW: grant
GW-->>U: 200 List
U->>GW: POST /api/v1/pl/applications/{id}/manual-check
GW->>PE: hasPermission("APPLICATION_PL","MANUAL_CHECK")
PE-->>GW: grant
GW->>CORE: markManualCheck(id)
CORE-->>GW: ok
GW-->>U: 200
U->>GW: POST /api/v1/pl/applications/{id}/approve
GW->>PE: hasPermission("APPLICATION_PL","APPROVE")
PE-->>GW: grant
GW->>CORE: approve(id)
CORE-->>GW: ok
GW-->>U: 200
```

Focused Class Diagram (PL):
```mermaid
classDiagram
class PlApplication {+Long id
+String status
+Instant createdAt
}
class PlService {+listByStatus();+manualCheck();+approve();}
class PlController {+getList();+manualCheck();+approve();}
PlController --> PlService
PlService --> PlApplication
```

#### 37.2 BOT — Credit Card Applications
Use Case (CC Ops):
```mermaid
graph LR
REV[Checker] --> UC1[View CC List]
REV --> UC2[Manual Check]
APP[Approver] --> UC3[Validate & Forward]
APP --> UC4[Approve/Reject]
SA[Security Admin] --> UC5[Export CC Transactions]
```

Sequence (Comparison → Upload → Submit to CW via Core):
```mermaid
sequenceDiagram
participant U as Checker/Approver
participant GW as Gateway
participant CORE as Core (CC)
U->>GW: GET /api/v1/cc/applications/{id}
GW->>CORE: getDetail(id)
CORE-->>GW: detail
U->>GW: POST /api/v1/cc/applications/{id}/forward
GW->>CORE: forwardToCardWorks(id)
CORE-->>GW: status queued
GW-->>U: 202 Accepted
```

Focused Class Diagram (CC):
```mermaid
classDiagram
class CcApplication {+Long id
+String status
+String cardType
}
class CcService {+getDetail();+forwardToCardWorks();}
class CcController {+getDetail();+forward();}
CcController --> CcService
CcService --> CcApplication
```

#### 37.3 BOT — Whistleblowing Cases
Use Case:
```mermaid
graph LR
CO[Compliance Officer] --> UC1[List Cases]
CO --> UC2[Assign Case]
CO --> UC3[Resolve/Reject Case]
```

Sequence (Assign → Resolve):
```mermaid
sequenceDiagram
participant CO as Compliance
participant GW as Gateway
participant CORE as Core (Whistle)
CO->>GW: POST /api/v1/whistle/cases/{id}/assign
GW->>CORE: assignCase(id,user)
CORE-->>GW: ok
GW-->>CO: 200
CO->>GW: POST /api/v1/whistle/cases/{id}/resolve
GW->>CORE: resolveCase(id)
CORE-->>GW: ok
GW-->>CO: 200
```

Focused Class Diagram:
```mermaid
classDiagram
class WhistleCase {+Long id
+String status
}
class WhistleService {+assign();+resolve();}
class WhistleController {+assign();+resolve();}
WhistleController --> WhistleService
WhistleService --> WhistleCase
```

#### 37.4 BOT — RBAC Management
Use Case:
```mermaid
graph LR
SA[Security Admin] --> UC1[Create Role]
SA --> UC2[Assign User Roles]
SA --> UC3[Review Permissions]
```

Sequence (Assign Role):
```mermaid
sequenceDiagram
participant SA as Security Admin
participant GW as Gateway
participant RS as RbacService
SA->>GW: POST /api/v1/rbac/users/{uid}/roles {roleId}
GW->>RS: assign(uid, roleId)
RS-->>GW: ok
GW-->>SA: 200
```

Focused Class Diagram:
```mermaid
classDiagram
class Role {+Long id
+String name}
class Permission {+Long id
+String resource
+String action}
class UserRole {+Long userId
+Long roleId}
class RbacService {+assign();+remove();+listRoles();}
class RbacController {+assign();+remove();+getRoles();}
RbacController --> RbacService
RbacService --> Role
RbacService --> Permission
```

#### 37.5 BOT — Product Configuration
Use Case:
```mermaid
graph LR
CM[Campaign/Product Admin] --> UC1[Create/Update CC Product]
CM --> UC2[Create/Update PL Product]
```

Sequence (Create CC Product):
```mermaid
sequenceDiagram
participant CM as Product Admin
participant GW as Gateway
participant S as ProductService
CM->>GW: POST /api/v1/products/cc {payload}
GW->>S: createCc(payload)
S-->>GW: productId
GW-->>CM: 201 Created
```

#### 37.6 Customer — Credit Card Webform
Use Case:
```mermaid
graph LR
CUS[Customer] --> UC1[Scan QR / Direct Access]
CUS --> UC2[Fill CC Application]
CUS --> UC3[Upload Documents]
CUS --> UC4[Submit]
```

Sequence (Mobile Flow):
```mermaid
sequenceDiagram
participant C as Customer
participant GW as Gateway
participant CORE as Core (CC Web)
C->>GW: POST /api/v1/web/cc/applications {data}
GW->>CORE: submitCc(data)
CORE-->>GW: appId
GW-->>C: 201 + appId
```

#### 37.7 Customer — Whistleblowing
Use Case:
```mermaid
graph LR
PUB[Public/Employee] --> UC1[Open Form]
PUB --> UC2[Submit Report]
```

Sequence:
```mermaid
sequenceDiagram
participant P as Reporter
participant GW as Gateway
participant U as Utility (Mailer)
P->>GW: POST /api/v1/web/whistle/reports {payload}
GW->>U: sendComplianceEmail(payload)
U-->>GW: ok
GW-->>P: 200 Submitted
```

#### 37.8 Customer — Rewards
Use Case:
```mermaid
graph LR
CUS[Customer] --> UC1[Check Rewards]
```

Sequence:
```mermaid
sequenceDiagram
participant C as Customer
participant GW as Gateway
participant CORE as Core (Rewards)
participant DW as DW010 Loader
C->>GW: POST /api/v1/web/rewards/query {phone,last4}
GW->>CORE: resolve(accountEncrypted)
CORE->>DW: readMaster()
DW-->>CORE: rewardData
CORE-->>GW: {available,expiring,expiryDate}
GW-->>C: 200 ApiResponse
``` 