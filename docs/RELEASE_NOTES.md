## 0.0.1-beta.33 — 2025-10-15

- common: Enable JPA auditing in gateway
- rbac: Add role matrix/module DTOs; enhance RBAC service for role matrix
- auth: Update role management controller, service, repositories, and permission entity
- db: Add DML V3_29 remove obsolete permissions; DML V3_37 seed permissions and menus
- user: Detail API now returns supervisor and alternate as objects `{ id, username, fullName, email }`

Notes:
- Flyway applies new DML automatically. No breaking API changes.

