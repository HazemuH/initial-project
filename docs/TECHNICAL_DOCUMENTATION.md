# Technical Documentation - BIOMEDILAB API

## Table of Contents
1. [System Architecture](#system-architecture)
2. [Technology Stack](#technology-stack)
3. [Security Architecture](#security-architecture)
4. [Database Design](#database-design)
5. [API Design Principles](#api-design-principles)
6. [Authentication & Authorization](#authentication--authorization)
7. [Performance Optimization](#performance-optimization)
8. [Monitoring & Observability](#monitoring--observability)
9. [Deployment Architecture](#deployment-architecture)
10. [Disaster Recovery](#disaster-recovery)
11. [Development Guidelines](#development-guidelines)
12. [Troubleshooting Guide](#troubleshooting-guide)

## System Architecture

### Overview
The BIOMEDILAB API follows a microservices architecture pattern with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────────┐
│                         Load Balancer                            │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                      API Gateway (Spring Cloud Gateway)          │
│  - Rate Limiting                                                 │
│  - Request Routing                                               │
│  - Circuit Breaking                                              │
│  - Security Headers                                              │
└─────────────────────────────────────────────────────────────────┘
                    │                           │
        ┌──────────────────────┐    ┌──────────────────────┐
        │    Gateway Service    │    │     Core Service     │
        │  - Authentication     │    │  - Business Logic    │
        │  - Authorization      │    │  - Domain Services   │
        │  - User Management    │    │  - Transaction Mgmt  │
        │  - Session Management │    │                      │
        └──────────────────────┘    └──────────────────────┘
                    │                           │
┌─────────────────────────────────────────────────────────────────┐
│                        Common Library                            │
│  - Base Entities                                                 │
│  - Specifications                                                │
│  - Response Wrappers                                             │
│  - Utilities                                                     │
└─────────────────────────────────────────────────────────────────┘
                    │                           │
┌──────────────────┬─────────────────┬─────────────────┬──────────┐
│   PostgreSQL     │      Redis      │    RabbitMQ     │   LDAP   │
│  - Primary DB    │  - Cache        │  - Audit Queue  │  - Auth  │
│  - Transactions  │  - Sessions     │  - Events       │  - Users │
└──────────────────┴─────────────────┴─────────────────┴──────────┘
```

### Service Communication
- **Synchronous**: REST APIs with circuit breakers
- **Asynchronous**: RabbitMQ for audit events
- **Caching**: Redis for session and permission caching

## Technology Stack

### Core Technologies
| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| Framework | Spring Boot | 3.3.2 | Application framework |
| Security | Spring Security | 6.3.x | Authentication & Authorization |
| Database | PostgreSQL | 16+ | Primary data store |
| Cache | Redis | 7+ | Session & cache management |
| Message Queue | RabbitMQ | 3.12+ | Audit & event processing |
| Build Tool | Gradle | 8.8 | Build automation |
| Java | OpenJDK | 21 | Runtime |

### Libraries & Dependencies
| Library | Purpose |
|---------|---------|
| Spring Data JPA | ORM and database access |
| Flyway | Database migrations |
| Lombok | Boilerplate reduction |
| Nimbus JOSE JWT | JWT token handling |
| Bucket4j | Rate limiting |
| Spring LDAP | LDAP integration |
| Micrometer | Metrics collection |
| Logback | Structured logging |

## Security Architecture

### Defense in Depth Strategy

```
Layer 1: Network Security
├── WAF (Web Application Firewall)
├── DDoS Protection
└── IP Whitelisting

Layer 2: Transport Security
├── TLS 1.3 Enforcement
├── Certificate Pinning
└── HSTS Headers

Layer 3: Application Security
├── Authentication
│   ├── Form-based (Superadmin/Regular)
│   └── JWT (API)
├── Authorization
│   ├── RBAC
│   └── Dynamic Permissions
├── Session Security
│   ├── Redis-backed Sessions
│   ├── Session Fixation Protection
│   └── Concurrent Session Control
└── Input Validation
    ├── Bean Validation
    └── XSS Protection

Layer 4: Data Security
├── Encryption at Rest
├── Encryption in Transit
└── PII Masking in Logs
```

### Security Headers Configuration
```java
Content-Security-Policy: default-src 'self'; frame-ancestors 'none'
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
X-XSS-Protection: 1; mode=block
Strict-Transport-Security: max-age=31536000; includeSubDomains
Referrer-Policy: strict-origin-when-cross-origin
Permissions-Policy: geolocation=(), microphone=(), camera=()
```

### CSRF Protection Strategy
- **Superadmin**: Enhanced 256-bit tokens
- **Regular Users**: Standard 128-bit tokens
- **APIs**: Token-based authentication (CSRF disabled)

## Database Design

### Schema Overview
```sql
-- Users and Authentication
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│      users      │     │  user_sessions  │     │ superadmin_users│
├─────────────────┤     ├─────────────────┤     ├─────────────────┤
│ id (UUID)       │◄────┤ user_id         │     │ id (UUID)       │
│ username        │     │ session_id      │     │ username        │
│ email           │     │ access_token    │     │ email           │
│ password_hash   │     │ refresh_token   │     │ password_hash   │
│ status          │     │ expires_at      │     │ is_system_user  │
│ ldap_dn         │     │ ip_address      │     │ deletion_protect│
└─────────────────┘     └─────────────────┘     └─────────────────┘

-- RBAC System
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│      roles      │     │   user_roles    │     │   permissions   │
├─────────────────┤     ├─────────────────┤     ├─────────────────┤
│ id (UUID)       │◄────┤ user_id         │     │ id (UUID)       │
│ code            │     │ role_id         ├────►│ code            │
│ name            │     │ active          │     │ resource        │
│ is_system       │     │ assigned_at     │     │ action          │
└─────────────────┘     └─────────────────┘     └─────────────────┘
         │                                                │
         └────────────────┬──────────────────────────────┘
                          │
                  ┌───────────────┐
                  │role_permissions│
                  ├───────────────┤
                  │ role_id       │
                  │ permission_id │
                  │ active        │
                  └───────────────┘

-- Security & Audit
┌─────────────────┐     ┌─────────────────┐
│security_policies│     │   audit_logs    │
├─────────────────┤     ├─────────────────┤
│ id (UUID)       │     │ id (UUID)       │
│ password_rules  │     │ username        │
│ session_rules   │     │ action          │
│ lockout_rules   │     │ resource        │
│ is_default      │     │ timestamp       │
└─────────────────┘     └─────────────────┘
```

### Database Optimization
- **Indexes**: On foreign keys, username, email, session_id
- **Partitioning**: Audit logs by month
- **Connection Pooling**: HikariCP with 20 connections
- **Query Optimization**: Using JPA Specifications for dynamic queries

## API Design Principles

### RESTful Standards
```
GET    /api/v1/resources       - List resources
POST   /api/v1/resources       - Create resource
GET    /api/v1/resources/{id}  - Get specific resource
PUT    /api/v1/resources/{id}  - Update resource
DELETE /api/v1/resources/{id}  - Delete resource
```

### Response Format
```json
{
  "success": true|false,
  "data": {
    // Response payload
  },
  "error": {
    "code": "ERROR_CODE",
    "message": "Human readable message",
    "details": ["field_errors"]
  },
  "meta": {
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5
  },
  "timestamp": "2024-11-27T10:30:00Z"
}
```

### Versioning Strategy
- URL Path Versioning: `/api/v1/`, `/api/v2/`
- Backward compatibility for 2 major versions
- Deprecation notices in headers

### Error Handling
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse> handleValidation() {
        // Return 422 with field errors
    }
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handleNotFound() {
        // Return 404
    }
    
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse> handleUnauthorized() {
        // Return 401
    }
}
```

## Authentication & Authorization

### Authentication Flows

#### 1. Form-based Authentication (UI)
```
Client                    Gateway                    LDAP/DB
  │                          │                          │
  ├─── POST /auth/login ────►│                          │
  │    (username, password)  │                          │
  │                          ├─── Validate ─────────────►
  │                          │                          │
  │                          │◄─── User Details ────────┤
  │                          │                          │
  │                          ├─── Create Session        │
  │                          ├─── Store in Redis        │
  │                          │                          │
  │◄─── Session Cookie ──────┤                          │
  │     CSRF Token           │                          │
```

#### 2. JWT Authentication (API)
```
Client                    Gateway                    JWT Service
  │                          │                          │
  ├─── POST /api/login ─────►│                          │
  │    (credentials)         │                          │
  │                          ├─── Generate JWT ─────────►
  │                          │    (RSA signing)         │
  │                          │                          │
  │◄─── Access Token ────────┤                          │
  │     Refresh Token        │                          │
  │                          │                          │
  ├─── GET /api/resource ────►                          │
  │    Bearer Token          ├─── Validate JWT ────────►
  │                          │                          │
  │◄─── Protected Resource ──┤                          │
```

### Authorization Model

#### RBAC Implementation
```java
@PreAuthorize("hasPermission(#resource, #action)")
public ResponseEntity<?> accessResource(String resource, String action) {
    // Dynamic permission checking
}

// Permission Evaluator
public class CustomPermissionEvaluator implements PermissionEvaluator {
    public boolean hasPermission(Authentication auth, Object resource, Object action) {
        // Check user -> roles -> permissions
        // Check against path, HTTP method, and custom rules
    }
}
```

#### Permission Structure
```
Permission: USER_MANAGEMENT_CREATE
├── Resource: USER_MANAGEMENT
├── Action: CREATE
├── Path Pattern: /api/v1/users/**
└── HTTP Methods: POST

Role: USER_ADMIN
├── Permissions:
│   ├── USER_MANAGEMENT_CREATE
│   ├── USER_MANAGEMENT_READ
│   ├── USER_MANAGEMENT_UPDATE
│   └── USER_MANAGEMENT_DELETE
└── Menu Access:
    ├── User List
    └── User Details
```

## Performance Optimization

### Caching Strategy
```
┌─────────────────────────────────────────┐
│           Cache Layers                   │
├─────────────────────────────────────────┤
│ L1: Spring Cache (@Cacheable)           │
│     - Method level caching              │
│     - TTL: 5 minutes                    │
├─────────────────────────────────────────┤
│ L2: Redis Cache                         │
│     - Distributed cache                 │
│     - Session storage                   │
│     - Permission cache                  │
│     - TTL: 30 minutes                   │
├─────────────────────────────────────────┤
│ L3: Database Query Cache                │
│     - Hibernate 2nd level cache         │
│     - Query result caching              │
└─────────────────────────────────────────┘
```

### Database Optimization
- **Connection Pooling**: HikariCP with optimal settings
- **Lazy Loading**: Fetch only required data
- **Batch Processing**: For bulk operations
- **Query Optimization**: Using indexes and explain plans

### API Performance
- **Pagination**: Default 20, max 100 items
- **Field Filtering**: Select only needed fields
- **Response Compression**: GZIP enabled
- **HTTP/2**: For multiplexing

## Monitoring & Observability

### Metrics Collection
```yaml
Management Endpoints:
  /actuator/health       - Health status
  /actuator/metrics      - Application metrics
  /actuator/prometheus   - Prometheus format
  /actuator/info         - Application info

Custom Metrics:
  - Authentication success/failure rates
  - Session creation/invalidation counts
  - API response times by endpoint
  - Database query performance
  - Cache hit/miss ratios
```

### Logging Strategy
```java
// Structured logging with correlation IDs
@Slf4j
public class AuthService {
    public void authenticate(String username) {
        MDC.put("correlation_id", UUID.randomUUID().toString());
        MDC.put("username", username);
        
        log.info("Authentication attempt", 
            kv("event", "auth_attempt"),
            kv("ip", getClientIp()));
    }
}
```

### Distributed Tracing
- **Trace ID**: Propagated across services
- **Span ID**: Individual operation tracking
- **Integration**: With Zipkin/Jaeger

## Deployment Architecture

### Container Strategy
```dockerfile
# Multi-stage build
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./gradlew build

FROM eclipse-temurin:21-jre-alpine
COPY --from=build /app/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Kubernetes Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: biomedilab-api-gateway
spec:
  replicas: 3
  selector:
    matchLabels:
      app: biomedilab-api-gateway
  template:
    spec:
      containers:
      - name: gateway
        image: biomedilab-api-gateway:latest
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "1000m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
```

### Environment Configuration
```yaml
Production:
  - Blue-Green deployment
  - Auto-scaling based on CPU/Memory
  - Health checks every 30s
  - Graceful shutdown with 30s timeout

Staging:
  - Single instance
  - Full production config
  - Synthetic monitoring

Development:
  - Docker Compose
  - Local services
  - Debug enabled
```

## Disaster Recovery

### Backup Strategy
```
Database Backups:
├── Full Backup: Daily at 2 AM
├── Incremental: Every 6 hours
├── Transaction Logs: Continuous
└── Retention: 30 days

Redis Backups:
├── RDB Snapshots: Every hour
├── AOF: Enabled for durability
└── Retention: 7 days

Configuration Backups:
├── Git repository
├── Encrypted secrets in vault
└── Infrastructure as Code
```

### Recovery Procedures
1. **Database Recovery**
   ```bash
   # Point-in-time recovery
   pg_restore -d biomedilab_db -t "2024-11-27 10:00:00" backup.dump
   ```

2. **Service Recovery**
   ```bash
   # Rolling restart
   kubectl rollout restart deployment/biomedilab-api-gateway
   ```

3. **Data Integrity Checks**
   ```sql
   -- Verify user counts
   SELECT COUNT(*) FROM users WHERE created_at > NOW() - INTERVAL '1 day';
   
   -- Check audit continuity
   SELECT MAX(created_at) FROM audit_logs;
   ```

## Development Guidelines

### Code Organization
```
com.biomedilab.gateway/
├── auth/                 # Authentication domain
│   ├── controller/      # REST endpoints
│   ├── service/         # Business logic
│   ├── repository/      # Data access
│   ├── entity/          # JPA entities
│   ├── dto/             # Data transfer objects
│   └── specification/   # Query specifications
├── common/              # Shared components
│   ├── config/          # Configuration classes
│   ├── security/        # Security utilities
│   ├── exception/       # Exception handlers
│   └── aspect/          # Cross-cutting concerns
└── user/                # User management domain
```

### Coding Standards
```java
// Use constructor injection
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
}

// Use Optional for nullable returns
public Optional<User> findByUsername(String username) {
    return userRepository.findByUsername(username);
}

// Validate inputs
public void createUser(@Valid CreateUserRequest request) {
    // Implementation
}

// Use meaningful variable names
public List<UserSession> getActiveSessionsForUser(String userId) {
    LocalDateTime now = LocalDateTime.now();
    return sessionRepository.findByUserIdAndExpiresAtAfter(userId, now);
}
```

### Testing Strategy
```
Unit Tests (80% coverage):
├── Service layer tests
├── Repository tests with @DataJpaTest
├── Controller tests with @WebMvcTest
└── Utility class tests

Integration Tests:
├── API endpoint tests
├── Security configuration tests
├── Database migration tests
└── Cache behavior tests

Performance Tests:
├── Load testing with JMeter
├── Stress testing
└── Endurance testing
```

## Troubleshooting Guide

### Common Issues

#### 1. Authentication Failures
```bash
# Check LDAP connectivity
ldapsearch -x -H ldap://localhost:389 -D "cn=admin,dc=biomedilab,dc=co,dc=id" -W

# Verify Redis sessions
redis-cli
> KEYS SPRING:SESSION:*
> TTL <session-key>

# Check user status
SELECT username, status, failed_attempts, locked_until 
FROM users WHERE username = 'john.doe';
```

#### 2. Performance Issues
```bash
# Database slow queries
SELECT query, calls, mean_time 
FROM pg_stat_statements 
ORDER BY mean_time DESC LIMIT 10;

# Redis memory usage
redis-cli INFO memory

# JVM heap analysis
jmap -heap <pid>
```

#### 3. Session Management
```java
// Debug session creation
@EventListener
public void handleSessionCreated(HttpSessionCreatedEvent event) {
    log.debug("Session created: {}", event.getSession().getId());
}

// Monitor concurrent sessions
SELECT u.username, COUNT(s.id) as session_count
FROM users u
JOIN user_sessions s ON u.id = s.user_id
WHERE s.expires_at > NOW()
GROUP BY u.username
HAVING COUNT(s.id) > 1;
```

### Debug Configuration
```yaml
logging:
  level:
    com.biomedilab: DEBUG
    org.springframework.security: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type: TRACE
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

### Health Check Endpoints
```bash
# Overall health
curl http://localhost:8080/actuator/health

# Detailed component health
curl http://localhost:8080/actuator/health/db
curl http://localhost:8080/actuator/health/redis
curl http://localhost:8080/actuator/health/ldap

# Custom health indicator
curl http://localhost:8080/actuator/health/security-policy
```

---

**Version**: 1.0.0  
**Last Updated**: November 2024  
**Maintained By**: Biomedilab Technology Team 