## [0.0.1-beta.14]

### Added
- Product Variant: DB sections for benefits, cashbacks, cashback notes, annual fees (header + details), and variant-level terms.
- JPA entities and repositories for all variant sections; derived delete methods.
- Variant DTOs extended to carry benefits, cashbacks, fee (wizard + details), terms.
- Service: upsert/read of variant sections, sequence assignment, and flush ordering.
- Upload/preview endpoints for variant cover, benefit logo, cashback logo, fee logo.
- Public media streaming controller under `/api/v1/public/media/**`.
- Public master variants now return `/media/.../preview` paths for images.
- Whistle: admin preview endpoint to stream attachments.
- Whistle: complete specification builder with LocalDateTime range predicates.
- Roles: criteria-enabled listing using `query=` param and returns `RoleDto`.

### Changed
- Variant reordering and deletes refactored to pure JPA (no native queries); derived finders + saveAll.
- Public variants list maps fileIds to preview URLs.

### Fixed
- Unique constraint violations on variant section sequences by normalizing sequences and flushing deletes before inserts.

### Removed
- ProductVariant `code` field removed from entity, DTOs, spec; Flyway migrations added to drop index and column.


