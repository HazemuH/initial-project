# Core Service Proxy Configuration Guide

## Overview

The BIOMEDILAB API Gateway now includes a proxy configuration that allows all core service endpoints to be accessed through the gateway. This provides centralized security, logging, and access control for core service APIs.

## Architecture

```
Client Request → Gateway (Port 8080) → Core Service (Port 8081)
     ↓               ↓                        ↓
/api/v1/core/*  → Proxy Layer  →  /api/v1/*
```

## URL Mapping

| Gateway Endpoint | Core Service Endpoint | Description |
|------------------|----------------------|-------------|
| `GET /api/v1/core/fields/*` | `GET /api/v1/fields/*` | Field Master operations |
| `GET /api/v1/core/products/*` | `GET /api/v1/products/*` | Product operations |
| `GET /api/v1/core/applications/*` | `GET /api/v1/applications/*` | Application operations |
| `GET /api/v1/core/master-data/*` | `GET /api/v1/master-data/*` | Master Data operations |

All HTTP methods (GET, POST, PUT, DELETE) are supported for each endpoint group.

## Security Features

### Authentication & Authorization
- All proxy endpoints require authentication through the gateway
- RBAC (Role-Based Access Control) is enforced at the gateway level
- Permissions required:
  - `FIELD_MASTER` for `/api/v1/core/fields/*`
  - `PRODUCT` for `/api/v1/core/products/*`
  - `APPLICATION` for `/api/v1/core/applications/*`
  - `MASTER_DATA` for `/api/v1/core/master-data/*`

### Request Security
- Headers are filtered to remove sensitive information
- Client IP forwarding for audit trails
- Request correlation IDs for tracing
- Timeout protection (configurable)

## Configuration

### Gateway Configuration (`application.yml`)

```yaml
# Core Service Configuration
core:
  service:
    url: ${CORE_SERVICE_URL:http://localhost:8081}
    timeout:
      connect: ${CORE_SERVICE_CONNECT_TIMEOUT:5000}
      read: ${CORE_SERVICE_READ_TIMEOUT:30000}
```

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `CORE_SERVICE_URL` | `http://localhost:8081` | Core service base URL |
| `CORE_SERVICE_CONNECT_TIMEOUT` | `5000` | Connection timeout (ms) |
| `CORE_SERVICE_READ_TIMEOUT` | `30000` | Read timeout (ms) |

## Usage Examples

### 1. Get All Field Masters

```bash
# Through Gateway (recommended)
curl -X GET "http://localhost:8080/api/v1/core/fields" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json"

# Direct to Core (not recommended in production)
curl -X GET "http://localhost:8081/api/v1/fields" \
  -H "Content-Type: application/json"
```

### 2. Create New Product

```bash
# Through Gateway
curl -X POST "http://localhost:8080/api/v1/core/products" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Personal Loan",
    "description": "Personal loan product",
    "isActive": true
  }'
```

### 3. Get Applications with Pagination

```bash
# Through Gateway
curl -X GET "http://localhost:8080/api/v1/core/applications?page=0&size=10&sort=createdAt,desc" \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json"
```

## Error Handling

### Gateway Error Responses

```json
{
  "success": false,
  "message": "Core service unavailable: Connection refused",
  "timestamp": "2024-09-04T11:45:00Z",
  "path": "/api/v1/core/fields"
}
```

### Common Error Scenarios

1. **Core Service Unavailable** (503)
   ```json
   {
     "success": false,
     "message": "Core service unavailable: Connection refused"
   }
   ```

2. **Timeout Error** (503)
   ```json
   {
     "success": false,
     "message": "Core service unavailable: Read timeout"
   }
   ```

3. **Authorization Error** (403)
   ```json
   {
     "success": false,
     "message": "Access denied: Insufficient permissions"
   }
   ```

## Monitoring & Logging

### Request Logging
- All proxy requests are logged with correlation IDs
- Response times and status codes are tracked
- Client IP addresses are recorded for audit

### Metrics Available
- Request count per endpoint
- Response time percentiles
- Error rates by status code
- Connection pool metrics

### Health Checks
The gateway includes health checks for core service connectivity:

```bash
curl -X GET "http://localhost:8080/actuator/health"
```

## Development & Testing

### Local Development Setup

1. **Start Core Service**
   ```bash
   cd api/biomedilab-api
   ./gradlew :core:bootRun
   ```

2. **Start Gateway Service**
   ```bash
   cd api/biomedilab-api
   ./gradlew :gateway:bootRun
   ```

3. **Test Proxy Functionality**
   ```bash
   # Test health endpoint
   curl -X GET "http://localhost:8080/actuator/health"
   
   # Test proxy endpoint (requires authentication)
   curl -X GET "http://localhost:8080/api/v1/core/fields" \
     -H "Authorization: Bearer {token}"
   ```

### Running Tests

```bash
# Run proxy service tests
./gradlew :gateway:test --tests "*ProxyServiceTest*"

# Run all gateway tests
./gradlew :gateway:test
```

## Production Considerations

### Load Balancing
For production deployment with multiple core service instances:

```yaml
core:
  service:
    url: ${CORE_SERVICE_URL:http://core-service-loadbalancer:8081}
```

### Circuit Breaker (Future Enhancement)
Consider implementing circuit breaker pattern for resilience:
- Automatic failover
- Request throttling
- Health-based routing

### Caching (Future Enhancement)
Add caching layer for frequently accessed data:
- Redis-based response caching
- Cache invalidation strategies
- TTL configuration per endpoint

## API Documentation

The proxy endpoints are automatically documented in Swagger UI:
- Gateway Swagger: `http://localhost:8080/swagger-ui.html`
- Core Service Swagger: `http://localhost:8081/swagger-ui.html`

## Security Best Practices

1. **Always use the gateway in production** - Direct access to core service should be restricted
2. **Configure proper timeouts** - Prevent hanging requests
3. **Monitor proxy metrics** - Track performance and errors
4. **Use HTTPS in production** - Encrypt all traffic
5. **Implement rate limiting** - Protect against abuse
6. **Regular security audits** - Review access patterns and logs

## Troubleshooting

### Common Issues

1. **Connection Refused**
   - Check if core service is running
   - Verify core service URL configuration
   - Check network connectivity

2. **Authentication Failures**
   - Verify JWT token is valid
   - Check user permissions in gateway
   - Review RBAC configuration

3. **Timeout Errors**
   - Increase timeout values if needed
   - Check core service performance
   - Monitor database connectivity

### Debug Mode

Enable debug logging for proxy operations:

```yaml
logging:
  level:
    com.biomedilab.gateway.proxy: DEBUG
```

## Future Enhancements

1. **Service Discovery** - Auto-discovery of core service instances
2. **Request/Response Transformation** - Data format conversion
3. **Rate Limiting** - Per-user/per-endpoint limits
4. **Caching** - Response caching for performance
5. **Circuit Breaker** - Fault tolerance patterns
6. **Metrics Dashboard** - Real-time monitoring UI
