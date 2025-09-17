# Security Guide - Bank Mayapada BOT API

## Table of Contents
1. [Security Overview](#security-overview)
2. [Authentication Security](#authentication-security)
3. [Authorization & Access Control](#authorization--access-control)
4. [Data Protection](#data-protection)
5. [Network Security](#network-security)
6. [Application Security](#application-security)
7. [Security Monitoring](#security-monitoring)
8. [Incident Response](#incident-response)
9. [Compliance Requirements](#compliance-requirements)
10. [Security Checklist](#security-checklist)

## Security Overview

### Security Architecture
The BOT API implements a comprehensive defense-in-depth strategy:

```
┌─────────────────────────────────────────────────────────┐
│                   Security Layers                        │
├─────────────────────────────────────────────────────────┤
│ 1. Perimeter Security                                    │
│    - WAF, DDoS Protection, IP Whitelisting              │
├─────────────────────────────────────────────────────────┤
│ 2. Network Security                                      │
│    - TLS 1.3, Certificate Pinning, VPN                  │
├─────────────────────────────────────────────────────────┤
│ 3. Application Security                                  │
│    - Authentication, Authorization, Input Validation     │
├─────────────────────────────────────────────────────────┤
│ 4. Data Security                                         │
│    - Encryption at Rest/Transit, Key Management         │
├─────────────────────────────────────────────────────────┤
│ 5. Operational Security                                  │
│    - Monitoring, Logging, Incident Response             │
└─────────────────────────────────────────────────────────┘
```

### Security Principles
1. **Least Privilege**: Users and services have minimum required permissions
2. **Defense in Depth**: Multiple security layers
3. **Zero Trust**: Verify everything, trust nothing
4. **Fail Secure**: System fails to a secure state
5. **Security by Design**: Security built into every component

## Authentication Security

### Multi-Factor Authentication (MFA)
```java
@Component
public class MfaService {
    
    public void sendOtp(User user) {
        String otp = generateSecureOtp();
        // Store OTP in Redis with TTL
        redisTemplate.opsForValue().set(
            "otp:" + user.getId(), 
            otp, 
            5, 
            TimeUnit.MINUTES
        );
        // Send via secure channel
        smsService.sendOtp(user.getPhone(), otp);
    }
    
    public boolean verifyOtp(User user, String providedOtp) {
        String storedOtp = redisTemplate.opsForValue().get("otp:" + user.getId());
        if (storedOtp != null && constantTimeEquals(storedOtp, providedOtp)) {
            redisTemplate.delete("otp:" + user.getId());
            return true;
        }
        return false;
    }
}
```

### Password Security
```java
@Component
public class PasswordPolicyEnforcer {
    
    public ValidationResult validatePassword(String password, User user) {
        ValidationResult result = new ValidationResult();
        
        // Length check
        if (password.length() < securityPolicy.getMinPasswordLength()) {
            result.addError("Password must be at least " + 
                securityPolicy.getMinPasswordLength() + " characters");
        }
        
        // Complexity check
        if (!password.matches(".*[A-Z].*")) {
            result.addError("Password must contain uppercase letters");
        }
        if (!password.matches(".*[a-z].*")) {
            result.addError("Password must contain lowercase letters");
        }
        if (!password.matches(".*[0-9].*")) {
            result.addError("Password must contain numbers");
        }
        if (!password.matches(".*[@#$%^&+=!].*")) {
            result.addError("Password must contain special characters");
        }
        
        // Dictionary check
        if (commonPasswordChecker.isCommon(password)) {
            result.addError("Password is too common");
        }
        
        // User info check
        if (containsUserInfo(password, user)) {
            result.addError("Password cannot contain personal information");
        }
        
        // History check
        if (isInPasswordHistory(password, user)) {
            result.addError("Password was recently used");
        }
        
        return result;
    }
}
```

### Session Security
```java
@Configuration
public class SessionSecurityConfig {
    
    @Bean
    public HttpSessionIdResolver httpSessionIdResolver() {
        return new CustomSessionIdResolver();
    }
    
    @Component
    public class CustomSessionIdResolver implements HttpSessionIdResolver {
        
        @Override
        public List<String> resolveSessionIds(HttpServletRequest request) {
            // Check for session fixation attack
            String sessionId = extractSessionId(request);
            if (sessionId != null && isValidSessionFormat(sessionId)) {
                // Validate session domain
                if (validateSessionDomain(request, sessionId)) {
                    return Collections.singletonList(sessionId);
                }
            }
            return Collections.emptyList();
        }
        
        private boolean validateSessionDomain(HttpServletRequest request, String sessionId) {
            String domain = request.getServerName();
            String sessionDomain = extractDomainFromSession(sessionId);
            return allowedDomains.contains(domain) && domain.equals(sessionDomain);
        }
    }
}
```

## Authorization & Access Control

### Dynamic RBAC Implementation
```java
@Component
public class DynamicPermissionEvaluator implements PermissionEvaluator {
    
    @Override
    public boolean hasPermission(Authentication auth, Object targetDomainObject, Object permission) {
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        
        User user = (User) auth.getPrincipal();
        String resource = (String) targetDomainObject;
        String action = (String) permission;
        
        // Check user permissions
        Set<Permission> permissions = getUserPermissions(user);
        
        // Evaluate against request
        return permissions.stream()
            .anyMatch(p -> matchesPermission(p, resource, action, getRequestDetails()));
    }
    
    private boolean matchesPermission(Permission permission, String resource, 
                                    String action, RequestDetails details) {
        // Resource match
        if (!pathMatcher.match(permission.getResourcePath(), details.getPath())) {
            return false;
        }
        
        // Action match
        if (!permission.getAction().equals(action)) {
            return false;
        }
        
        // HTTP method match
        if (!permission.getHttpMethods().contains(details.getMethod())) {
            return false;
        }
        
        // Time-based access control
        if (!isWithinTimeWindow(permission)) {
            return false;
        }
        
        // IP-based access control
        if (!isAllowedFromIp(permission, details.getClientIp())) {
            return false;
        }
        
        return true;
    }
}
```

### Attribute-Based Access Control (ABAC)
```java
@Component
public class AbacPolicyEngine {
    
    public boolean evaluate(Subject subject, Resource resource, Action action, Environment env) {
        // Load applicable policies
        List<Policy> policies = policyRepository.findApplicablePolicies(
            subject.getAttributes(),
            resource.getAttributes(),
            action.getType()
        );
        
        // Evaluate policies
        for (Policy policy : policies) {
            PolicyResult result = evaluatePolicy(policy, subject, resource, action, env);
            if (result == PolicyResult.DENY) {
                auditLog("Access denied", subject, resource, action, policy);
                return false;
            }
        }
        
        auditLog("Access granted", subject, resource, action, null);
        return true;
    }
    
    private PolicyResult evaluatePolicy(Policy policy, Subject subject, 
                                      Resource resource, Action action, Environment env) {
        // Evaluate conditions
        for (Condition condition : policy.getConditions()) {
            if (!evaluateCondition(condition, subject, resource, action, env)) {
                return PolicyResult.NOT_APPLICABLE;
            }
        }
        
        // All conditions met
        return policy.getEffect();
    }
}
```

## Data Protection

### Encryption at Rest
```java
@Component
public class DataEncryptionService {
    
    private final AESKey dataEncryptionKey;
    
    @PostConstruct
    public void init() {
        // Load DEK from secure key management service
        this.dataEncryptionKey = keyManagementService.getDataEncryptionKey();
    }
    
    public String encryptSensitiveData(String plaintext) {
        try {
            // Generate IV
            byte[] iv = new byte[16];
            secureRandom.nextBytes(iv);
            
            // Encrypt
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec parameterSpec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.ENCRYPT_MODE, dataEncryptionKey, parameterSpec);
            
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            
            // Combine IV and ciphertext
            byte[] encrypted = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, encrypted, 0, iv.length);
            System.arraycopy(ciphertext, 0, encrypted, iv.length, ciphertext.length);
            
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new EncryptionException("Failed to encrypt data", e);
        }
    }
}
```

### Field-Level Encryption
```java
@Entity
public class User {
    
    @Id
    private String id;
    
    private String username;
    
    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "email_encrypted")
    private String email;
    
    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "phone_encrypted")
    private String phoneNumber;
    
    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "national_id_encrypted")
    private String nationalId;
}

@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {
    
    @Autowired
    private DataEncryptionService encryptionService;
    
    @Override
    public String convertToDatabaseColumn(String attribute) {
        return attribute == null ? null : encryptionService.encrypt(attribute);
    }
    
    @Override
    public String convertToEntityAttribute(String dbData) {
        return dbData == null ? null : encryptionService.decrypt(dbData);
    }
}
```

### Data Masking
```java
@Component
public class DataMaskingService {
    
    public String maskEmail(String email) {
        if (email == null) return null;
        String[] parts = email.split("@");
        if (parts.length != 2) return "***";
        
        String local = parts[0];
        String domain = parts[1];
        
        if (local.length() <= 3) {
            return "***@" + domain;
        }
        
        return local.substring(0, 2) + "***" + "@" + domain;
    }
    
    public String maskPhoneNumber(String phone) {
        if (phone == null || phone.length() < 10) return "***";
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 3);
    }
    
    public String maskNationalId(String id) {
        if (id == null || id.length() < 6) return "***";
        return "****" + id.substring(id.length() - 4);
    }
}
```

## Network Security

### TLS Configuration
```java
@Configuration
public class TlsConfig {
    
    @Bean
    public TomcatServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory();
        factory.addAdditionalTomcatConnectors(createSecureConnector());
        return factory;
    }
    
    private Connector createSecureConnector() {
        Connector connector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
        Http11NioProtocol protocol = (Http11NioProtocol) connector.getProtocolHandler();
        
        // TLS configuration
        protocol.setSSLEnabled(true);
        protocol.setSslProtocol("TLS");
        protocol.setSslEnabledProtocols("TLSv1.3,TLSv1.2");
        
        // Cipher suites (only strong ciphers)
        protocol.setCiphers(String.join(",",
            "TLS_AES_256_GCM_SHA384",
            "TLS_AES_128_GCM_SHA256",
            "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
            "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
        ));
        
        // Certificate configuration
        protocol.setKeystoreFile(keystorePath);
        protocol.setKeystorePass(keystorePassword);
        protocol.setKeyAlias(keyAlias);
        
        // Client certificate validation
        protocol.setClientAuth("want");
        protocol.setTruststoreFile(truststorePath);
        protocol.setTruststorePass(truststorePassword);
        
        connector.setPort(8443);
        connector.setScheme("https");
        connector.setSecure(true);
        
        return connector;
    }
}
```

### IP Whitelisting
```java
@Component
public class IpWhitelistFilter extends OncePerRequestFilter {
    
    @Value("${security.ip.whitelist}")
    private List<String> whitelistedIps;
    
    @Value("${security.ip.whitelist.ranges}")
    private List<String> whitelistedRanges;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String clientIp = extractClientIp(request);
        
        if (!isWhitelisted(clientIp)) {
            log.warn("Access denied from non-whitelisted IP: {}", clientIp);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }
        
        filterChain.doFilter(request, response);
    }
    
    private boolean isWhitelisted(String ip) {
        // Check exact match
        if (whitelistedIps.contains(ip)) {
            return true;
        }
        
        // Check CIDR ranges
        for (String range : whitelistedRanges) {
            if (isInRange(ip, range)) {
                return true;
            }
        }
        
        return false;
    }
}
```

## Application Security

### Input Validation
```java
@Component
public class InputSanitizer {
    
    private static final Pattern XSS_PATTERN = Pattern.compile(
        "(<script.*?>.*?</script>)|" +
        "(<.*?javascript:.*?>)|" +
        "(<.*?onerror=.*?>)|" +
        "(<.*?onload=.*?>)",
        Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL
    );
    
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        "(.*\\b(SELECT|INSERT|UPDATE|DELETE|DROP|UNION|ALTER)\\b.*)",
        Pattern.CASE_INSENSITIVE
    );
    
    public String sanitizeInput(String input) {
        if (input == null) return null;
        
        // Remove potential XSS
        String sanitized = XSS_PATTERN.matcher(input).replaceAll("");
        
        // HTML encode special characters
        sanitized = HtmlUtils.htmlEscape(sanitized);
        
        // Check for SQL injection attempts
        if (SQL_INJECTION_PATTERN.matcher(sanitized).matches()) {
            throw new SecurityException("Potential SQL injection detected");
        }
        
        return sanitized;
    }
    
    public void validateFilename(String filename) {
        // Path traversal check
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new SecurityException("Invalid filename");
        }
        
        // Extension whitelist
        String extension = FilenameUtils.getExtension(filename);
        if (!allowedExtensions.contains(extension.toLowerCase())) {
            throw new SecurityException("File type not allowed");
        }
    }
}
```

### CORS Configuration
```java
@Configuration
public class CorsConfig {
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allowed origins (no wildcards in production)
        configuration.setAllowedOrigins(Arrays.asList(
            "https://app.bankmayapada.co.id",
            "https://admin.bankmayapada.co.id"
        ));
        
        // Allowed methods
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
        
        // Allowed headers
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-Requested-With",
            "X-CSRF-TOKEN"
        ));
        
        // Exposed headers
        configuration.setExposedHeaders(Arrays.asList(
            "X-Total-Count",
            "X-Page-Number",
            "X-Page-Size"
        ));
        
        // Credentials
        configuration.setAllowCredentials(true);
        
        // Max age
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        
        return source;
    }
}
```

### Security Headers
```java
@Component
public class SecurityHeadersFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                  HttpServletResponse response,
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // Strict Transport Security
        response.setHeader("Strict-Transport-Security", 
            "max-age=31536000; includeSubDomains; preload");
        
        // Content Security Policy
        response.setHeader("Content-Security-Policy", 
            "default-src 'self'; " +
            "script-src 'self' 'unsafe-inline' 'unsafe-eval'; " +
            "style-src 'self' 'unsafe-inline'; " +
            "img-src 'self' data: https:; " +
            "connect-src 'self' https://api.bankmayapada.co.id; " +
            "font-src 'self'; " +
            "object-src 'none'; " +
            "media-src 'self'; " +
            "frame-src 'none';");
        
        // Other security headers
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-XSS-Protection", "1; mode=block");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("Permissions-Policy", 
            "geolocation=(), microphone=(), camera=()");
        
        // Remove server header
        response.setHeader("Server", "");
        
        filterChain.doFilter(request, response);
    }
}
```

## Security Monitoring

### Real-time Threat Detection
```java
@Component
public class ThreatDetectionService {
    
    @EventListener
    public void handleAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        String username = event.getAuthentication().getName();
        String ip = getClientIp();
        
        // Check for brute force attack
        long failureCount = incrementFailureCount(username, ip);
        if (failureCount >= 5) {
            blockIp(ip, Duration.ofMinutes(30));
            alertSecurityTeam("Brute force attack detected", username, ip);
        }
        
        // Check for credential stuffing
        if (isCredentialStuffingPattern(username, ip)) {
            blockIp(ip, Duration.ofHours(24));
            alertSecurityTeam("Credential stuffing detected", username, ip);
        }
    }
    
    @Scheduled(fixedDelay = 60000)
    public void detectAnomalies() {
        // Detect unusual access patterns
        List<AnomalyEvent> anomalies = queryAnomalousEvents();
        for (AnomalyEvent anomaly : anomalies) {
            if (anomaly.getSeverity() >= Severity.HIGH) {
                alertSecurityTeam("Anomaly detected", anomaly);
            }
        }
    }
}
```

### Security Event Logging
```java
@Aspect
@Component
public class SecurityAuditAspect {
    
    @Around("@annotation(SecurityAudit)")
    public Object auditSecurityEvent(ProceedingJoinPoint joinPoint) throws Throwable {
        SecurityAuditEvent event = new SecurityAuditEvent();
        event.setTimestamp(Instant.now());
        event.setUser(getCurrentUser());
        event.setAction(joinPoint.getSignature().getName());
        event.setResource(extractResource(joinPoint));
        event.setIpAddress(getClientIp());
        
        try {
            Object result = joinPoint.proceed();
            event.setStatus("SUCCESS");
            event.setResult(sanitizeResult(result));
            return result;
        } catch (Exception e) {
            event.setStatus("FAILURE");
            event.setError(e.getMessage());
            throw e;
        } finally {
            // Log to secure audit trail
            auditLogger.log(event);
            
            // Send to SIEM
            siemConnector.send(event);
        }
    }
}
```

## Incident Response

### Incident Response Plan
```java
@Component
public class IncidentResponseHandler {
    
    public void handleSecurityIncident(SecurityIncident incident) {
        // 1. Contain
        containIncident(incident);
        
        // 2. Assess
        IncidentSeverity severity = assessSeverity(incident);
        
        // 3. Notify
        notifyStakeholders(incident, severity);
        
        // 4. Investigate
        Investigation investigation = startInvestigation(incident);
        
        // 5. Remediate
        RemediationPlan plan = createRemediationPlan(investigation);
        executeRemediation(plan);
        
        // 6. Document
        documentIncident(incident, investigation, plan);
        
        // 7. Post-mortem
        schedulePostMortem(incident);
    }
    
    private void containIncident(SecurityIncident incident) {
        switch (incident.getType()) {
            case DATA_BREACH:
                // Revoke compromised credentials
                revokeAffectedCredentials(incident);
                // Block affected IPs
                blockAffectedIps(incident);
                break;
                
            case MALWARE:
                // Isolate affected systems
                isolateSystems(incident.getAffectedSystems());
                break;
                
            case DDOS:
                // Enable DDoS protection
                enableDdosProtection();
                // Scale infrastructure
                autoScale(incident.getTargetService());
                break;
        }
    }
}
```

### Forensic Data Collection
```java
@Component
public class ForensicDataCollector {
    
    public ForensicPackage collectForensicData(String incidentId) {
        ForensicPackage pkg = new ForensicPackage(incidentId);
        
        // System state
        pkg.addSystemSnapshot(captureSystemState());
        
        // Memory dump
        pkg.addMemoryDump(captureMemoryDump());
        
        // Network connections
        pkg.addNetworkConnections(captureNetworkState());
        
        // Process list
        pkg.addProcessList(captureProcessList());
        
        // Logs
        pkg.addLogs(collectRelevantLogs(incidentId));
        
        // Database state
        pkg.addDatabaseSnapshot(captureDatabaseState());
        
        // Encrypt package
        return encryptForensicPackage(pkg);
    }
}
```

## Compliance Requirements

### Regulatory Compliance
| Regulation | Requirements | Implementation |
|------------|--------------|----------------|
| PCI DSS | Card data protection | Field encryption, tokenization |
| ISO 27001 | Information security | ISMS implementation |
| GDPR | Data privacy | Consent management, data deletion |
| OJK | Financial services | Audit trails, reporting |

### Compliance Monitoring
```java
@Component
public class ComplianceMonitor {
    
    @Scheduled(cron = "0 0 2 * * *") // Daily at 2 AM
    public void runComplianceChecks() {
        ComplianceReport report = new ComplianceReport();
        
        // PCI DSS checks
        report.addCheck("PCI-DSS-1.1", checkFirewallConfiguration());
        report.addCheck("PCI-DSS-2.1", checkDefaultPasswords());
        report.addCheck("PCI-DSS-3.4", checkCardDataEncryption());
        
        // ISO 27001 checks
        report.addCheck("ISO-27001-A.9", checkAccessControl());
        report.addCheck("ISO-27001-A.12", checkOperationalSecurity());
        
        // GDPR checks
        report.addCheck("GDPR-Art-17", checkDataDeletion());
        report.addCheck("GDPR-Art-25", checkPrivacyByDesign());
        
        // Generate report
        generateComplianceReport(report);
        
        // Alert on failures
        if (report.hasFailures()) {
            alertComplianceTeam(report);
        }
    }
}
```

## Security Checklist

### Development Phase
- [ ] Code review for security vulnerabilities
- [ ] Static Application Security Testing (SAST)
- [ ] Dependency vulnerability scanning
- [ ] Secure coding standards compliance
- [ ] Input validation implementation
- [ ] Output encoding implementation
- [ ] Authentication/authorization testing
- [ ] Error handling without information leakage

### Pre-Production
- [ ] Dynamic Application Security Testing (DAST)
- [ ] Penetration testing
- [ ] Security configuration review
- [ ] SSL/TLS configuration testing
- [ ] Security headers verification
- [ ] Access control testing
- [ ] Data encryption verification
- [ ] Backup and recovery testing

### Production Deployment
- [ ] Production security hardening
- [ ] Firewall rules configuration
- [ ] IDS/IPS activation
- [ ] Security monitoring setup
- [ ] Incident response plan activation
- [ ] Security patch management
- [ ] Regular vulnerability assessments
- [ ] Compliance audit preparation

### Ongoing Operations
- [ ] Daily security log review
- [ ] Weekly vulnerability scans
- [ ] Monthly security metrics review
- [ ] Quarterly penetration testing
- [ ] Annual security audit
- [ ] Continuous security training
- [ ] Incident response drills
- [ ] Security awareness programs

---

**Version**: 1.0.0  
**Last Updated**: November 2024  
**Security Contact**: security@bankmayapada.co.id  
**24/7 Security Hotline**: +62-21-SECURITY 