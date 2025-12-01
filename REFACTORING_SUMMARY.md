# Refactoring Summary: biomedilab → Template Project

## Overview
This project has been refactored from a biomedilab-specific project to a generic template project.

## Major Changes

### 1. Project Structure
- **Root Project Name**: `biomedilab-api` → `api-template`
- **Package Structure**: `com.biomedilab.*` → `com.example.*`
- **Service Names**:
  - `biomedilab-api-gateway` → `template-gateway`
  - `biomedilab-core` → `template-core`
  - `biomedilab-utility` → `template-utility`

### 2. Database Names
- `biomedilab_gateway` → `template_gateway`
- `biomedilab_core` → `template_core`
- `biomedilab_utility` → `template_utility`
- Database user: `biomedilab` → `template`

### 3. Java Classes Renamed
- `BiomedilabApiGatewayApplication` → `ApiGatewayApplication`
- `BiomedilabAuthenticationProvider` → `TemplateAuthenticationProvider`
- Method names updated (e.g., `biomedilabApiSecurityFilterChain` → `templateApiSecurityFilterChain`)

### 4. Configuration Updates
- **Queue Names**: `biomedilab.*` → `template.*`
- **Exchange Names**: `biomedilab.*` → `template.*`
- **JWT Issuer**: `BIOMEDILAB-API` → `TEMPLATE-API`
- **Cache Prefixes**: `BIOMEDILAB_API:` → `TEMPLATE_API:`
- **Email Domains**: `@biomedilab.co.id` → `@example.com`

### 5. Directory Structure
All Java source directories have been moved:
- `src/main/java/com/biomedilab/*` → `src/main/java/com/example/*`
- `src/test/java/com/biomedilab/*` → `src/test/java/com/example/*`

### 6. Documentation
- README.md updated to generic template description
- All references to biomedilab removed or replaced
- License and support sections made generic

### 7. Docker & Infrastructure
- Docker compose files updated with new service names
- Database initialization scripts updated
- Environment variables renamed

### 8. Postman Collections
- Collection names updated to template names
- Environment variables updated

## Files Changed
- 463 Java files (package declarations and imports)
- All application.yml files
- All docker-compose.yml files
- All documentation files
- Postman collection files
- Build configuration files

## Next Steps for Customization
1. Update package names from `com.example.*` to your organization's package structure
2. Replace `template` service names with your project names
3. Update database names to match your naming convention
4. Customize CORS allowed origins
5. Update LDAP configuration if needed
6. Replace email domains and URLs
7. Update README and documentation with your project details

## Notes
- All biomedilab-specific business logic has been preserved but renamed
- The project structure and architecture remain the same
- This is now a generic Spring Boot API template ready for customization
