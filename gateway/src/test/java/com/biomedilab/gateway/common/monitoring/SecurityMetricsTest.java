package com.biomedilab.gateway.common.monitoring;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Security Metrics Tests")
class SecurityMetricsTest {

    private SecurityMetrics securityMetrics;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        securityMetrics = new SecurityMetrics(meterRegistry);
    }

    @Test
    @DisplayName("Should record authentication success")
    void shouldRecordAuthSuccess() {
        securityMetrics.recordAuthSuccess("REGULAR");
        securityMetrics.recordAuthSuccess("ADMIN");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getAuthSuccessTotal()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Should record authentication failure")
    void shouldRecordAuthFailure() {
        securityMetrics.recordAuthFailure("INVALID_PASSWORD");
        securityMetrics.recordAuthFailure("USER_NOT_FOUND");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getAuthFailureTotal()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Should record authentication blocked")
    void shouldRecordAuthBlocked() {
        securityMetrics.recordAuthBlocked("ACCOUNT_LOCKED");
        securityMetrics.recordAuthBlocked("IP_BLOCKED");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getAuthBlockedTotal()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Should record API requests")
    void shouldRecordApiRequests() {
        securityMetrics.recordApiRequest("GET", "/api/users");
        securityMetrics.recordApiRequest("POST", "/api/users");
        securityMetrics.recordApiRequest("PUT", "/api/users/1");
        
        // Verify the methods can be called without exception
        // The actual metrics are stored in the meter registry
        assertThat(meterRegistry.get("security.api.requests").counter().count()).isEqualTo(3.0);
    }

    @Test
    @DisplayName("Should record API unauthorized")
    void shouldRecordApiUnauthorized() {
        securityMetrics.recordApiUnauthorized("/api/admin");
        securityMetrics.recordApiUnauthorized("/api/sensitive");
        
        // Verify the methods can be called without exception
        assertThat(meterRegistry.get("security.api.unauthorized").counter().count()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Should record API forbidden")
    void shouldRecordApiForbidden() {
        securityMetrics.recordApiForbidden("/api/admin");
        securityMetrics.recordApiForbidden("/api/sensitive");
        
        // Verify the methods can be called without exception
        assertThat(meterRegistry.get("security.api.forbidden").counter().count()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Should handle authentication timer")
    void shouldHandleAuthTimer() {
        Timer.Sample sample = securityMetrics.startAuthTimer();
        assertThat(sample).isNotNull();
        
        securityMetrics.recordAuthDuration(sample);
        // Timer should be stopped and recorded
        assertThat(meterRegistry.get("security.auth.duration").timer().count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should handle API timer")
    void shouldHandleApiTimer() {
        Timer.Sample sample = securityMetrics.startApiTimer();
        assertThat(sample).isNotNull();
        
        securityMetrics.recordApiResponse(sample, "GET", "/api/users", 200);
        // Timer should be stopped and recorded
        assertThat(meterRegistry.get("security.api.response.time.by.endpoint").timer().count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should manage active sessions")
    void shouldManageActiveSessions() {
        securityMetrics.incrementActiveSessions();
        securityMetrics.incrementActiveSessions();
        securityMetrics.incrementActiveSessions();
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getActiveSessions()).isEqualTo(3);
        
        securityMetrics.decrementActiveSessions();
        securityMetrics.decrementActiveSessions();
        
        snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getActiveSessions()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should update concurrent sessions automatically")
    void shouldUpdateConcurrentSessionsAutomatically() {
        securityMetrics.incrementActiveSessions();
        securityMetrics.incrementActiveSessions();
        securityMetrics.incrementActiveSessions();
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getMaxConcurrentSessions()).isEqualTo(3);
        
        // Decrement sessions
        securityMetrics.decrementActiveSessions();
        securityMetrics.decrementActiveSessions();
        
        // Max concurrent should still be 3
        snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getMaxConcurrentSessions()).isEqualTo(3);
    }

    @Test
    @DisplayName("Should record threat detection")
    void shouldRecordThreatDetection() {
        securityMetrics.recordThreatDetected("BRUTE_FORCE");
        securityMetrics.recordThreatDetected("SQL_INJECTION");
        securityMetrics.recordThreatDetected("XSS");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getThreatsDetected()).isEqualTo(3.0);
    }

    @Test
    @DisplayName("Should record IP blocked")
    void shouldRecordIpBlocked() {
        securityMetrics.recordIpBlocked("BRUTE_FORCE");
        securityMetrics.recordIpBlocked("MALICIOUS_ACTIVITY");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getIpsBlocked()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Should record rate limit exceeded")
    void shouldRecordRateLimitExceeded() {
        securityMetrics.recordRateLimitExceeded("192.168.1.1", "/api/login");
        securityMetrics.recordRateLimitExceeded("192.168.1.2", "/api/login");
        securityMetrics.recordRateLimitExceeded("192.168.1.1", "/api/users");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getRateLimitExceeded()).isEqualTo(3.0);
    }

    @Test
    @DisplayName("Should record JWT issued")
    void shouldRecordJwtIssued() {
        securityMetrics.recordJwtIssued("ACCESS_TOKEN");
        securityMetrics.recordJwtIssued("REFRESH_TOKEN");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getJwtIssued()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Should record JWT validated")
    void shouldRecordJwtValidated() {
        securityMetrics.recordJwtValidated();
        securityMetrics.recordJwtValidated();
        securityMetrics.recordJwtValidated();
        
        // This method doesn't have a getter in the snapshot, so we verify it can be called
        // The actual metric is stored in the meter registry
        assertThat(meterRegistry.get("security.jwt.validated").counter().count()).isEqualTo(3.0);
    }

    @Test
    @DisplayName("Should record JWT expired")
    void shouldRecordJwtExpired() {
        securityMetrics.recordJwtExpired();
        securityMetrics.recordJwtExpired();
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getJwtExpired()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("Should record JWT blacklisted")
    void shouldRecordJwtBlacklisted() {
        securityMetrics.recordJwtBlacklisted();
        securityMetrics.recordJwtBlacklisted();
        securityMetrics.recordJwtBlacklisted();
        
        // This method doesn't have a getter in the snapshot, so we verify it can be called
        assertThat(meterRegistry.get("security.jwt.blacklisted").counter().count()).isEqualTo(3.0);
    }

    @Test
    @DisplayName("Should register custom gauge")
    void shouldRegisterCustomGauge() {
        securityMetrics.registerGauge("custom.metric", "Custom metric description", () -> 42);
        
        Gauge gauge = meterRegistry.get("custom.metric").gauge();
        assertThat(gauge).isNotNull();
        assertThat(gauge.value()).isEqualTo(42.0);
    }

    @Test
    @DisplayName("Should get metrics snapshot")
    void shouldGetMetricsSnapshot() {
        // Record some metrics
        securityMetrics.recordAuthSuccess("REGULAR");
        securityMetrics.recordAuthFailure("INVALID_PASSWORD");
        securityMetrics.recordThreatDetected("BRUTE_FORCE");
        securityMetrics.incrementActiveSessions();
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        
        assertThat(snapshot.getAuthSuccessTotal()).isEqualTo(1.0);
        assertThat(snapshot.getAuthFailureTotal()).isEqualTo(1.0);
        assertThat(snapshot.getThreatsDetected()).isEqualTo(1.0);
        assertThat(snapshot.getActiveSessions()).isEqualTo(1);
        assertThat(snapshot.getMaxConcurrentSessions()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should handle different user types")
    void shouldHandleDifferentUserTypes() {
        securityMetrics.recordAuthSuccess("REGULAR");
        securityMetrics.recordAuthSuccess("ADMIN");
        securityMetrics.recordAuthSuccess("SUPERADMIN");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getAuthSuccessTotal()).isEqualTo(3.0);
        
        // Verify user type specific counters exist in the registry
        assertThat(meterRegistry.find("security.auth.success.by.type").counter()).isNotNull();
    }

    @Test
    @DisplayName("Should handle different threat types")
    void shouldHandleDifferentThreatTypes() {
        securityMetrics.recordThreatDetected("BRUTE_FORCE");
        securityMetrics.recordThreatDetected("SQL_INJECTION");
        securityMetrics.recordThreatDetected("XSS");
        securityMetrics.recordThreatDetected("CSRF");
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getThreatsDetected()).isEqualTo(4.0);
        
        // Verify threat type specific counters exist in the registry
        assertThat(meterRegistry.find("security.threats.by.type").counter()).isNotNull();
    }

    @Test
    @DisplayName("Should handle session management edge cases")
    void shouldHandleSessionManagementEdgeCases() {
        // Start with 0 sessions
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getActiveSessions()).isEqualTo(0);
        assertThat(snapshot.getMaxConcurrentSessions()).isEqualTo(0);
        
        // Decrement when already at 0 (should not go negative)
        securityMetrics.decrementActiveSessions();
        snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getActiveSessions()).isEqualTo(0);
        
        // Increment and verify
        securityMetrics.incrementActiveSessions();
        snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getActiveSessions()).isEqualTo(1);
        assertThat(snapshot.getMaxConcurrentSessions()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should handle rapid metric updates")
    void shouldHandleRapidMetricUpdates() {
        // Rapidly increment and decrement sessions
        for (int i = 0; i < 100; i++) {
            securityMetrics.incrementActiveSessions();
        }
        
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getActiveSessions()).isEqualTo(100);
        assertThat(snapshot.getMaxConcurrentSessions()).isEqualTo(100);
        
        // Rapidly decrement
        for (int i = 0; i < 100; i++) {
            securityMetrics.decrementActiveSessions();
        }
        
        snapshot = securityMetrics.getSnapshot();
        assertThat(snapshot.getActiveSessions()).isEqualTo(0);
        assertThat(snapshot.getMaxConcurrentSessions()).isEqualTo(100); // Max should remain
    }
} 
