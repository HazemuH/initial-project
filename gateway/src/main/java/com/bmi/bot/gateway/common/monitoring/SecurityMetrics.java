package com.bmi.bot.gateway.common.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Security Metrics for monitoring and observability
 * Provides real-time security metrics for Prometheus/Grafana
 */
@Slf4j
@Component
public class SecurityMetrics {
    
    private final MeterRegistry meterRegistry;
    
    // Authentication metrics
    private final Counter authSuccessCounter;
    private final Counter authFailureCounter;
    private final Counter authBlockedCounter;
    private final Timer authDurationTimer;
    
    // API access metrics
    private final Counter apiRequestCounter;
    private final Counter apiUnauthorizedCounter;
    private final Counter apiForbiddenCounter;
    private final Timer apiResponseTimer;
    
    // Session metrics
    private final AtomicInteger activeSessions = new AtomicInteger(0);
    private final AtomicInteger concurrentSessions = new AtomicInteger(0);
    
    // Threat metrics
    private final Counter threatDetectedCounter;
    private final Counter ipBlockedCounter;
    private final ConcurrentHashMap<String, AtomicInteger> threatsByType = new ConcurrentHashMap<>();
    
    // Rate limiting metrics
    private final Counter rateLimitExceededCounter;
    
    // JWT metrics
    private final Counter jwtIssuedCounter;
    private final Counter jwtValidatedCounter;
    private final Counter jwtExpiredCounter;
    private final Counter jwtBlacklistedCounter;
    
    public SecurityMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Initialize authentication metrics
        this.authSuccessCounter = Counter.builder("security.auth.success")
            .description("Successful authentication attempts")
            .tag("type", "authentication")
            .register(meterRegistry);
            
        this.authFailureCounter = Counter.builder("security.auth.failure")
            .description("Failed authentication attempts")
            .tag("type", "authentication")
            .register(meterRegistry);
            
        this.authBlockedCounter = Counter.builder("security.auth.blocked")
            .description("Blocked authentication attempts")
            .tag("type", "authentication")
            .register(meterRegistry);
            
        this.authDurationTimer = Timer.builder("security.auth.duration")
            .description("Authentication duration")
            .tag("type", "authentication")
            .register(meterRegistry);
        
        // Initialize API metrics
        this.apiRequestCounter = Counter.builder("security.api.requests")
            .description("Total API requests")
            .tag("type", "api")
            .register(meterRegistry);
            
        this.apiUnauthorizedCounter = Counter.builder("security.api.unauthorized")
            .description("Unauthorized API requests")
            .tag("type", "api")
            .register(meterRegistry);
            
        this.apiForbiddenCounter = Counter.builder("security.api.forbidden")
            .description("Forbidden API requests")
            .tag("type", "api")
            .register(meterRegistry);
            
        this.apiResponseTimer = Timer.builder("security.api.response.time")
            .description("API response time")
            .tag("type", "api")
            .register(meterRegistry);
        
        // Initialize session gauges
        Gauge.builder("security.sessions.active", activeSessions, AtomicInteger::get)
            .description("Currently active sessions")
            .tag("type", "session")
            .register(meterRegistry);
            
        Gauge.builder("security.sessions.concurrent", concurrentSessions, AtomicInteger::get)
            .description("Maximum concurrent sessions")
            .tag("type", "session")
            .register(meterRegistry);
        
        // Initialize threat metrics
        this.threatDetectedCounter = Counter.builder("security.threats.detected")
            .description("Security threats detected")
            .tag("type", "threat")
            .register(meterRegistry);
            
        this.ipBlockedCounter = Counter.builder("security.threats.ip.blocked")
            .description("IPs blocked due to threats")
            .tag("type", "threat")
            .register(meterRegistry);
        
        // Initialize rate limiting metrics
        this.rateLimitExceededCounter = Counter.builder("security.ratelimit.exceeded")
            .description("Rate limit exceeded events")
            .tag("type", "ratelimit")
            .register(meterRegistry);
        
        // Initialize JWT metrics
        this.jwtIssuedCounter = Counter.builder("security.jwt.issued")
            .description("JWT tokens issued")
            .tag("type", "jwt")
            .register(meterRegistry);
            
        this.jwtValidatedCounter = Counter.builder("security.jwt.validated")
            .description("JWT tokens validated")
            .tag("type", "jwt")
            .register(meterRegistry);
            
        this.jwtExpiredCounter = Counter.builder("security.jwt.expired")
            .description("JWT tokens expired")
            .tag("type", "jwt")
            .register(meterRegistry);
            
        this.jwtBlacklistedCounter = Counter.builder("security.jwt.blacklisted")
            .description("JWT tokens blacklisted")
            .tag("type", "jwt")
            .register(meterRegistry);
    }
    
    // Authentication metrics
    public void recordAuthSuccess(String userType) {
        authSuccessCounter.increment();
        meterRegistry.counter("security.auth.success.by.type", "userType", userType).increment();
    }
    
    public void recordAuthFailure(String reason) {
        authFailureCounter.increment();
        meterRegistry.counter("security.auth.failure.by.reason", "reason", reason).increment();
    }
    
    public void recordAuthBlocked(String reason) {
        authBlockedCounter.increment();
        meterRegistry.counter("security.auth.blocked.by.reason", "reason", reason).increment();
    }
    
    public Timer.Sample startAuthTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void recordAuthDuration(Timer.Sample sample) {
        sample.stop(authDurationTimer);
    }
    
    // API metrics
    public void recordApiRequest(String method, String path) {
        apiRequestCounter.increment();
        meterRegistry.counter("security.api.requests.by.endpoint", 
            "method", method, "path", path).increment();
    }
    
    public void recordApiUnauthorized(String path) {
        apiUnauthorizedCounter.increment();
        meterRegistry.counter("security.api.unauthorized.by.path", "path", path).increment();
    }
    
    public void recordApiForbidden(String path) {
        apiForbiddenCounter.increment();
        meterRegistry.counter("security.api.forbidden.by.path", "path", path).increment();
    }
    
    public Timer.Sample startApiTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void recordApiResponse(Timer.Sample sample, String method, String path, int status) {
        sample.stop(Timer.builder("security.api.response.time.by.endpoint")
            .tag("method", method)
            .tag("path", path)
            .tag("status", String.valueOf(status))
            .register(meterRegistry));
    }
    
    // Session metrics
    public void incrementActiveSessions() {
        activeSessions.incrementAndGet();
        updateConcurrentSessions();
    }
    
    public void decrementActiveSessions() {
        int current = activeSessions.get();
        if (current > 0) {
            activeSessions.decrementAndGet();
        }
    }
    
    private void updateConcurrentSessions() {
        int current = activeSessions.get();
        int max = concurrentSessions.get();
        if (current > max) {
            concurrentSessions.compareAndSet(max, current);
        }
    }
    
    // Threat metrics
    public void recordThreatDetected(String threatType) {
        threatDetectedCounter.increment();
        meterRegistry.counter("security.threats.by.type", "type", threatType).increment();
        threatsByType.computeIfAbsent(threatType, k -> new AtomicInteger()).incrementAndGet();
    }
    
    public void recordIpBlocked(String reason) {
        ipBlockedCounter.increment();
        meterRegistry.counter("security.threats.ip.blocked.by.reason", "reason", reason).increment();
    }
    
    // Rate limiting metrics
    public void recordRateLimitExceeded(String clientIp, String endpoint) {
        rateLimitExceededCounter.increment();
        meterRegistry.counter("security.ratelimit.exceeded.by.endpoint", 
            "endpoint", endpoint).increment();
    }
    
    // JWT metrics
    public void recordJwtIssued(String tokenType) {
        jwtIssuedCounter.increment();
        meterRegistry.counter("security.jwt.issued.by.type", "type", tokenType).increment();
    }
    
    public void recordJwtValidated() {
        jwtValidatedCounter.increment();
    }
    
    public void recordJwtExpired() {
        jwtExpiredCounter.increment();
    }
    
    public void recordJwtBlacklisted() {
        jwtBlacklistedCounter.increment();
    }
    
    // Custom gauge registration
    public void registerGauge(String name, String description, Supplier<Number> supplier) {
        Gauge.builder(name, supplier)
            .description(description)
            .register(meterRegistry);
    }
    
    // Get current metrics snapshot
    public SecurityMetricsSnapshot getSnapshot() {
        return SecurityMetricsSnapshot.builder()
            .authSuccessTotal(authSuccessCounter.count())
            .authFailureTotal(authFailureCounter.count())
            .authBlockedTotal(authBlockedCounter.count())
            .activeSessions(activeSessions.get())
            .maxConcurrentSessions(concurrentSessions.get())
            .threatsDetected(threatDetectedCounter.count())
            .ipsBlocked(ipBlockedCounter.count())
            .rateLimitExceeded(rateLimitExceededCounter.count())
            .jwtIssued(jwtIssuedCounter.count())
            .jwtExpired(jwtExpiredCounter.count())
            .build();
    }
    
    /**
     * Security metrics snapshot
     */
    @lombok.Builder
    @lombok.Data
    public static class SecurityMetricsSnapshot {
        private double authSuccessTotal;
        private double authFailureTotal;
        private double authBlockedTotal;
        private int activeSessions;
        private int maxConcurrentSessions;
        private double threatsDetected;
        private double ipsBlocked;
        private double rateLimitExceeded;
        private double jwtIssued;
        private double jwtExpired;
    }
} 