# Bank Mayapada BOT API

Enterprise-grade Banking Operations Technology API built with Spring Boot 3.3.2, providing secure authentication, authorization, and user management services.

## Architecture Overview

```mermaid
graph TB
    subgraph "Client Layer"
        WEB[Web Application]
        MOB[Mobile App]
        API[API Clients]
    end
    
    subgraph "API Gateway"
        GW[Spring Cloud Gateway]
        RL[Rate Limiter]
        AUTH[Auth Filter]
    end
    
    subgraph "Core Services"
        AS[Auth Service]
        US[User Service]
        RS[RBAC Service]
        PS[Policy Service]
    end
    
    subgraph "Infrastructure"
        DB[(PostgreSQL)]
        REDIS[(Redis)]
        LDAP[(LDAP Server)]
        MQ[RabbitMQ]
    end
    
    WEB --> GW
    MOB --> GW
    API --> GW
    
    GW --> AS
    GW --> US
    
    AS --> RS
    AS --> PS
    AS --> LDAP
    
    AS --> DB
    AS --> REDIS
    AS --> MQ
    US --> DB
    RS --> DB
    PS --> DB
```

## Features

### Security
- **Dual Authentication Systems**
  - Form-based login for UI (separate flows for superadmin/regular users)
  - JWT-based authentication for APIs
- **Enterprise RBAC** - Dynamic role-based access control down to menu level
- **LDAP Integration** - Seamless integration with corporate directory services
- **Enhanced Security**
  - CSRF protection with configurable token strength
  - Comprehensive security headers (HSTS, CSP, X-Frame-Options)
  - Session management with Redis
  - Rate limiting per user type
  - Domain validation for sessions

### User Management
- **Superadmin Users** - Self-managed, no LDAP, deletion-protected
- **Regular Users** - LDAP-authenticated, admin-managed
- **Session Management** - Concurrent session control, session invalidation
- **Audit Trails** - Comprehensive logging with RabbitMQ integration

### Technical Features
- **Clean Architecture** - Domain-driven design with clear separation of concerns
- **High Performance** - Redis caching, connection pooling, optimized queries
- **Monitoring** - Health checks, metrics, distributed tracing ready
- **API Standards** - RESTful design, standardized responses, OpenAPI documentation

## Prerequisites

- Java 21 (OpenJDK or Eclipse OpenJ9)
- PostgreSQL 16+
- Redis 7+
- RabbitMQ 3.12+
- LDAP Server (optional for development)
- Gradle 8.8+

## Installation

### 1. Clone the Repository
```bash
git clone https://github.com/bankmayapada/bot-api.git
cd bot-api
```

### 2. Configure Environment
Create `application-local.yml` in `gateway/src/main/resources/`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bot_db
    username: bot_user
    password: ${DB_PASSWORD}
  
  redis:
    host: localhost
    port: 6379
    password: ${REDIS_PASSWORD}
  
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

ldap:
  url: ldap://localhost:389
  base: dc=bankmayapada,dc=co,dc=id
  username: cn=admin,dc=bankmayapada,dc=co,dc=id
  password: ${LDAP_PASSWORD}

jwt:
  secret: ${JWT_SECRET}
  issuer: bot-api
  access-token-validity: 900 # 15 minutes
  refresh-token-validity: 86400 # 24 hours
```

### 3. Set Environment Variables
```bash
export DB_PASSWORD=your_db_password
export REDIS_PASSWORD=your_redis_password
export LDAP_PASSWORD=your_ldap_password
export JWT_SECRET=your_jwt_secret_min_32_chars
```

### 4. Initialize Database
```bash
# Create database
createdb -U postgres bot_db

# Run migrations
./gradlew :gateway:flywayMigrate
```

### 5. Build and Run
```bash
# Build all modules
./gradlew clean build

# Run with Docker Compose (recommended)
docker-compose up -d

# Or run individually
./gradlew :gateway:bootRun
./gradlew :core:bootRun
./gradlew :utility:bootRun
```

## Project Structure

```
bot-api/
├── common/              # Shared libraries and utilities
│   ├── base/           # Base entities and interfaces
│   ├── exception/      # Custom exceptions
│   ├── specification/  # JPA specifications
│   └── web/            # Web utilities and wrappers
├── gateway/            # API Gateway and main application
│   ├── auth/          # Authentication & authorization
│   ├── user/          # User management
│   ├── rbac/          # Role-based access control
│   └── security/      # Security configurations
├── core/              # Core business services
├── utility/           # Utility services
└── db/               # Database scripts and migrations
```

## Authentication Flows

### 1. Superadmin Login (Form-based)
```http
POST /auth/superadmin/login
Content-Type: application/x-www-form-urlencoded

username=superadmin&password=password
```

### 2. Regular User Login (Form-based)
```http
POST /auth/user/login
Content-Type: application/x-www-form-urlencoded

username=john.doe&password=password
```

### 3. API Authentication (JWT)
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "api_user",
  "password": "password"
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

### 4. Using JWT Token
```http
GET /api/v1/users/profile
Authorization: Bearer eyJhbGciOiJSUzI1NiIs...
```

## Postman Collection

- Location: `docs/postman/BOT_API_POSTMAN_COLLECTION.json`
- Import into Postman and set variables:
  - `base_url`: e.g., http://localhost:8080
  - `access_token`, `refresh_token`: will be auto-populated after Login
- Collection-level auth uses Bearer with `{{access_token}}`

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/login` | JWT login |
| POST | `/api/v1/auth/refresh` | Refresh JWT token |
| POST | `/api/v1/auth/logout` | Logout |
| GET | `/api/v1/auth/verify` | Verify token |

### User Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/users` | List users |
| POST | `/api/v1/users` | Create user |
| GET | `/api/v1/users/{id}` | Get user details |
| PUT | `/api/v1/users/{id}` | Update user |
| DELETE | `/api/v1/users/{id}` | Delete user |
| POST | `/api/v1/users/{id}/reset-password` | Reset password |
| GET | `/api/v1/users/{id}/sessions` | Get user sessions |

### Role & Permission Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/roles` | List roles |
| POST | `/api/v1/roles` | Create role |
| PUT | `/api/v1/roles/{id}` | Update role |
| DELETE | `/api/v1/roles/{id}` | Delete role |
| GET | `/api/v1/permissions` | List permissions |
| POST | `/api/v1/roles/{id}/permissions` | Assign permissions |

### Security Policy
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/security-policy` | Get current policy |
| PUT | `/api/v1/security-policy` | Update policy |

## Testing

### Run All Tests
```bash
./gradlew test integrationTest performanceTest
```

### Code Quality Checks
```bash
# Run all quality checks
./gradlew check

# Individual checks
./gradlew checkstyleMain
./gradlew pmdMain
./gradlew spotbugsMain
```

### Test Coverage
```bash
./gradlew jacocoTestReport
# Report available at: build/reports/jacoco/test/html/index.html
```

## Monitoring

### Health Check
```http
GET /actuator/health
```

### Metrics
```http
GET /actuator/metrics
GET /actuator/metrics/http.server.requests
```

### Custom Metrics
- Authentication success/failure rates
- Session creation/invalidation counts
- RBAC cache hit rates
- LDAP connection pool stats

## Security Considerations

1. **Environment Variables** - Never commit sensitive data
2. **HTTPS Only** - All production traffic must use TLS
3. **Rate Limiting** - Configured per user type
4. **Session Security** - Redis-backed with domain validation
5. **CSRF Protection** - Different token strengths for different user types
6. **Security Headers** - Comprehensive headers for XSS, clickjacking protection

## Configuration

### Key Configuration Files
- `application.yml` - Base configuration
- `application-dev.yml` - Development overrides
- `application-prod.yml` - Production settings
- `logback-spring.xml` - Logging configuration

### Important Properties
```yaml
# Session Configuration
server:
  servlet:
    session:
      timeout: 30m
      cookie:
        name: BMISESSIONID
        http-only: true
        secure: true
        same-site: strict

# Security Policy Defaults
security:
  policy:
    password-min-length: 8
    max-failed-attempts: 5
    lockout-duration: 30m
    session-timeout: 30m
    password-expiry-days: 90
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Code Standards
- Follow the established architecture patterns
- Maintain test coverage above 80%
- Ensure all quality checks pass
- Update documentation for API changes

## License

This project is proprietary software owned by Bank Mayapada. All rights reserved.

## Support

For support and questions:
- Email: tech-support@bankmayapada.co.id
- Internal Wiki: https://wiki.bankmayapada.co.id/bot-api
- Slack: #bot-api-support

## Acknowledgments

Built with enterprise-grade technologies:
- Spring Boot & Spring Security
- PostgreSQL & Redis
- RabbitMQ
- Docker & Kubernetes ready

---

**Version**: 1.0.0  
**Last Updated**: August 2025  
**Maintained By**: Bank Mayapada Technology Team 