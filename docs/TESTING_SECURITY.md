# Testing Security Features in Development

This guide explains how to test the security features of the BIOMEDILAB API in development mode.

## Development Profile

The application includes a development profile (`application-dev.yml`) that relaxes certain security constraints for easier testing while maintaining the core security architecture.

### Running in Development Mode

```bash
# Using Gradle
./gradlew bootRun --args='--spring.profiles.active=dev'

# Using Java
java -jar gateway/build/libs/gateway.jar --spring.profiles.active=dev

# Using Docker
docker run -e SPRING_PROFILES_ACTIVE=dev biomedilab-api-gateway
```

## Testing Security Features

### 1. **Data Encryption**

Test encryption/decryption of sensitive data:

```bash
# Test endpoint that uses encrypted fields
curl -X POST http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "phoneNumber": "+1234567890"
  }'

# The email and phone number will be encrypted in the database
# Query the database to verify encryption:
# SELECT email, phone_number FROM users WHERE username = 'testuser';
```

### 2. **IP Whitelisting**

Enable IP whitelisting in dev mode:

```bash
# Set environment variables
export IP_WHITELIST_ENABLED=true
export IP_WHITELIST_IPS="127.0.0.1,192.168.1.100"
export IP_WHITELIST_RANGES="10.0.0.0/8"

# Test from allowed IP
curl http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer $TOKEN"

# Test from non-whitelisted IP (will be blocked)
curl http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-Forwarded-For: 192.168.2.100"
```

### 3. **Threat Detection**

Test various threat detection scenarios:

#### Brute Force Attack Simulation
```bash
# Simulate multiple failed login attempts
for i in {1..11}; do
  curl -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"wrong'$i'"}'
done

# IP should be blocked after 10 failures
```

#### Credential Stuffing Detection
```bash
# Multiple IPs trying same username
for i in {1..6}; do
  curl -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -H "X-Forwarded-For: 192.168.1.$i" \
    -d '{"username":"victim","password":"wrong"}'
done

# User account should be temporarily locked
```

#### Scanning Attack Detection
```bash
# Simulate scanning for endpoints
for endpoint in admin users secret private; do
  curl http://localhost:8080/api/v1/$endpoint \
    -H "X-Forwarded-For: 192.168.1.200"
done

# IP should be blocked for scanning
```

### 4. **Network Security (TLS/SSL)**

#### Testing with Self-Signed Certificate

1. Generate self-signed certificate:
```bash
keytool -genkeypair -alias biomedilab-api-dev \
  -keyalg RSA -keysize 2048 \
  -storetype PKCS12 \
  -keystore biomedilab-api-dev.p12 \
  -validity 365 \
  -storepass changeit \
  -dname "CN=localhost, OU=Development, O=Biomedilab, L=Jakarta, C=ID"
```

2. Configure application:
```yaml
server:
  ssl:
    enabled: true
    key-store: classpath:biomedilab-api-dev.p12
    key-store-password: changeit
    key-store-type: PKCS12
    key-alias: biomedilab-api-dev
```

3. Test HTTPS connection:
```bash
# With certificate validation (will fail with self-signed)
curl https://localhost:8443/api/v1/auth/health

# Skip certificate validation (dev only!)
curl -k https://localhost:8443/api/v1/auth/health
```

#### Testing Certificate Pinning

```bash
# Enable certificate pinning
export CERT_PINNING_ENABLED=true
export CERT_PINS="SHA256:XXXXXX"

# Test with correct certificate
curl --cert client-cert.pem https://localhost:8443/api/v1/auth/health

# Test with different certificate (should fail)
curl --cert wrong-cert.pem https://localhost:8443/api/v1/auth/health
```

### 5. **Monitoring & Metrics**

Access monitoring endpoints:

```bash
# Health check
curl http://localhost:8080/actuator/health

# Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Security-specific metrics
curl http://localhost:8080/actuator/prometheus | grep security_

# Example metrics:
# security_auth_success_total
# security_auth_failure_total
# security_threats_detected_total
# security_sessions_active
# security_ratelimit_exceeded_total
```

### 6. **Rate Limiting**

Test rate limiting:

```bash
# Send rapid requests
for i in {1..100}; do
  curl http://localhost:8080/api/v1/users \
    -H "Authorization: Bearer $TOKEN" &
done

# Should see 429 Too Many Requests after limit
```

### 7. **Error Handling**

Test various error scenarios:

```bash
# Validation error
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":""}' 

# Malformed JSON
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{invalid json}'

# Method not allowed
curl -X DELETE http://localhost:8080/api/v1/auth/login

# Resource not found
curl http://localhost:8080/api/v1/nonexistent

# Unauthorized
curl http://localhost:8080/api/v1/users/me

# Forbidden
curl http://localhost:8080/api/v1/admin/users \
  -H "Authorization: Bearer $USER_TOKEN"
```

## Using Swagger UI

Access Swagger UI at: http://localhost:8080/swagger-ui.html

Features available:
- View all API endpoints
- Test endpoints directly from UI (in dev mode)
- View request/response schemas
- Download OpenAPI specification

## Docker Compose for Development

Create a `docker-compose.dev.yml`:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: biomedilab_gateway_dev
      POSTGRES_USER: biomedilab_dev
      POSTGRES_PASSWORD: biomedilab_dev_password
    ports:
      - "5432:5432"

  redis:
    image: redis:7
    ports:
      - "6379:6379"

  rabbitmq:
    image: rabbitmq:3-management
    ports:
      - "5672:5672"
      - "15672:15672"

  ldap:
    image: osixia/openldap:latest
    environment:
      LDAP_ORGANISATION: "Example Inc"
      LDAP_DOMAIN: "example.com"
      LDAP_ADMIN_PASSWORD: "admin"
    ports:
      - "389:389"

  biomedilab-api:
    build: .
    environment:
      SPRING_PROFILES_ACTIVE: dev
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/biomedilab_gateway_dev
      SPRING_REDIS_HOST: redis
      SPRING_RABBITMQ_HOST: rabbitmq
      LDAP_URL: ldap://ldap:389
    ports:
      - "8080:8080"
    depends_on:
      - postgres
      - redis
      - rabbitmq
      - ldap
```

Run with:
```bash
docker-compose -f docker-compose.dev.yml up
```

## Security Testing Tools

### 1. **OWASP ZAP**
```bash
# Run automated security scan
docker run -t owasp/zap2docker-stable zap-baseline.py \
  -t http://localhost:8080
```

### 2. **SQLMap** (Test SQL Injection)
```bash
sqlmap -u "http://localhost:8080/api/v1/users?id=1" \
  --headers="Authorization: Bearer $TOKEN"
```

### 3. **Nikto** (Web Scanner)
```bash
nikto -h http://localhost:8080
```

### 4. **JMeter** (Load Testing)
Create test plan to verify rate limiting and performance under load.

## Debug Mode Features

When `APP_DEBUG=true`:
- More detailed error messages
- Stack traces in development (never in production)
- SQL query logging
- Security event detailed logging

## Important Security Notes

1. **Development mode is NOT secure** - Never use dev configuration in production
2. **Self-signed certificates** - Only for development, not production
3. **Disabled security features** - Some features are relaxed for easier testing
4. **Test data** - Use fake/test data, never real customer data
5. **Credentials** - All dev credentials should be different from production

## Troubleshooting

### Certificate Issues
```bash
# Trust self-signed certificate (macOS)
security add-trusted-cert -d -r trustRoot -k /Library/Keychains/System.keychain biomedilab-api-dev.crt

# Trust self-signed certificate (Linux)
sudo cp biomedilab-api-dev.crt /usr/local/share/ca-certificates/
sudo update-ca-certificates
```

### Redis Connection
```bash
# Test Redis connection
redis-cli ping
redis-cli monitor  # Watch Redis commands
```

### LDAP Issues
```bash
# Test LDAP connection
ldapsearch -x -H ldap://localhost:389 -D "cn=admin,dc=example,dc=com" -W -b "dc=example,dc=com"
```

## Monitoring with Grafana

1. Run Prometheus and Grafana:
```yaml
prometheus:
  image: prom/prometheus
  volumes:
    - ./prometheus.yml:/etc/prometheus/prometheus.yml
  ports:
    - "9090:9090"

grafana:
  image: grafana/grafana
  ports:
    - "3000:3000"
```

2. Configure Prometheus to scrape metrics:
```yaml
scrape_configs:
  - job_name: 'biomedilab-api'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['biomedilab-api:8080']
```

3. Import security dashboard in Grafana for visualizing:
   - Authentication success/failure rates
   - Active sessions
   - Threat detection events
   - API response times
   - Rate limit violations 