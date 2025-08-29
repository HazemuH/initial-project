package com.bmi.bot.gateway.common.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Threat Detection Service for real-time security threat monitoring
 * Detects and responds to various attack patterns
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThreatDetectionService {
    
    private static final String THREAT_PREFIX = "THREAT:";
    private static final String BLOCKED_IP_PREFIX = "BLOCKED_IP:";
    private static final int MIN_BLOCKED_IPS_CRITICAL = 10;
    private static final int MIN_RECENT_THREATS_CRITICAL = 20;
    private static final int MIN_BLOCKED_IPS_HIGH = 5;
    private static final int MIN_RECENT_THREATS_HIGH = 10;
    private static final int MIN_BLOCKED_IPS_MEDIUM = 2;
    private static final int MIN_RECENT_THREATS_MEDIUM = 5;
    private static final int RAPID_ACCESS_THRESHOLD = 100;
    private static final int MIN_ACCESSES_FOR_ANALYSIS = 10;
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final ApplicationEventPublisher eventPublisher;
    
    @Value("${security.threat.detection.enabled:true}")
    private boolean threatDetectionEnabled;
    
    @Value("${security.threat.max.failures.per.ip:10}")
    private int maxFailuresPerIp;
    
    @Value("${security.threat.max.failures.per.user:5}")
    private int maxFailuresPerUser;
    
    @Value("${security.threat.block.duration.minutes:30}")
    private int blockDurationMinutes;
    
    // In-memory tracking for real-time analysis
    private final Map<String, AtomicInteger> ipFailureCount = new ConcurrentHashMap<>();
    private final Map<String, List<Instant>> ipAccessPatterns = new ConcurrentHashMap<>();
    private final Map<String, ThreatMetrics> threatMetrics = new ConcurrentHashMap<>();
    
    /**
     * Report authentication failure
     */
    @Async
    public void reportAuthenticationFailure(String username, String clientIp, String reason) {
        if (!threatDetectionEnabled) return;
        
        log.warn("Authentication failure - User: {}, IP: {}, Reason: {}", username, clientIp, reason);
        
        // Track IP failures
        String ipKey = THREAT_PREFIX + "AUTH_FAIL:IP:" + clientIp;
        Long ipCount = null;
        Long userCount = null;
        try {
            ipCount = redisTemplate.opsForValue().increment(ipKey);
            redisTemplate.expire(ipKey, Duration.ofHours(1));
            
            // Track user failures
            String userKey = THREAT_PREFIX + "AUTH_FAIL:USER:" + username;
            userCount = redisTemplate.opsForValue().increment(userKey);
            redisTemplate.expire(userKey, Duration.ofHours(1));
        } catch (org.springframework.data.redis.RedisConnectionFailureException ex) {
            log.warn("Redis unavailable while tracking auth failure. username={}, ip={}", username, clientIp);
        }
        
        // Check for brute force attack
        if (ipCount != null && ipCount >= maxFailuresPerIp) {
            handleBruteForceAttack(clientIp, username);
        }
        
        // Check for credential stuffing
        if (userCount != null && userCount >= maxFailuresPerUser) {
            handleCredentialStuffing(username, clientIp);
        }
        
        // Update metrics
        updateThreatMetrics(clientIp, ThreatType.AUTH_FAILURE);
    }
    
    /**
     * Report unauthorized access attempt
     */
    @Async
    public void reportUnauthorizedAccess(String clientIp, String path) {
        if (!threatDetectionEnabled) return;
        
        log.warn("Unauthorized access attempt - IP: {}, Path: {}", clientIp, path);
        
        String key = THREAT_PREFIX + "UNAUTH_ACCESS:" + clientIp;
        Long count = null;
        try {
            count = redisTemplate.opsForValue().increment(key);
            redisTemplate.expire(key, Duration.ofHours(1));
        } catch (org.springframework.data.redis.RedisConnectionFailureException ex) {
            log.warn("Redis unavailable while tracking unauthorized access. ip={}", clientIp);
        }
        
        if (count != null && count >= MIN_ACCESSES_FOR_ANALYSIS / 2) {
            handleScanningAttack(clientIp);
        }
        
        updateThreatMetrics(clientIp, ThreatType.UNAUTHORIZED_ACCESS);
    }
    
    /**
     * Report suspicious activity
     */
    @Async
    public void reportSuspiciousActivity(String clientIp, String activity, Map<String, Object> details) {
        if (!threatDetectionEnabled) return;
        
        log.warn("Suspicious activity detected - IP: {}, Activity: {}, Details: {}", 
            clientIp, activity, details);
        
        // Track access patterns
        ipAccessPatterns.computeIfAbsent(clientIp, k -> new ArrayList<>())
            .add(Instant.now());
        
        // Analyze patterns
        analyzeAccessPatterns(clientIp);
        
        updateThreatMetrics(clientIp, ThreatType.SUSPICIOUS_ACTIVITY);
    }
    
    /**
     * Check if IP is blocked
     */
    public boolean isIpBlocked(String clientIp) {
        String key = BLOCKED_IP_PREFIX + clientIp;
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (org.springframework.data.redis.RedisConnectionFailureException ex) {
            log.warn("Redis unavailable while checking IP block status. Allowing request. ip={}", clientIp);
            return false;
        }
    }
    
    /**
     * Block IP address
     */
    public void blockIpAddress(String clientIp, String reason, Duration duration) {
        String key = BLOCKED_IP_PREFIX + clientIp;
        try {
            redisTemplate.opsForValue().set(key, reason, duration);
        } catch (org.springframework.data.redis.RedisConnectionFailureException ex) {
            log.warn("Redis unavailable while blocking IP. ip={}, reason={}", clientIp, reason);
        }
        
        log.error("IP blocked - IP: {}, Reason: {}, Duration: {}", clientIp, reason, duration);
        
        // Publish security event
        eventPublisher.publishEvent(new SecurityThreatEvent(
            clientIp, 
            ThreatType.IP_BLOCKED, 
            reason, 
            Instant.now()
        ));
    }
    
    /**
     * Handle brute force attack
     */
    private void handleBruteForceAttack(String clientIp, String username) {
        log.error("Brute force attack detected - IP: {}, Target user: {}", clientIp, username);
        
        blockIpAddress(clientIp, "Brute force attack detected", Duration.ofMinutes(blockDurationMinutes));
        
        sendSecurityAlert("Brute Force Attack", Map.of(
            "ip", clientIp,
            "targetUser", username,
            "timestamp", Instant.now()
        ));
    }
    
    /**
     * Handle credential stuffing attack
     */
    private void handleCredentialStuffing(String username, String clientIp) {
        log.error("Credential stuffing detected - User: {}, IP: {}", username, clientIp);
        
        String lockKey = "USER_LOCK:" + username;
        try {
            redisTemplate.opsForValue().set(lockKey, "Credential stuffing detected", Duration.ofMinutes(15));
        } catch (org.springframework.data.redis.RedisConnectionFailureException ex) {
            log.warn("Redis unavailable while locking user after credential stuffing. username={}, ip={}", username, clientIp);
        }
        
        sendSecurityAlert("Credential Stuffing", Map.of(
            "username", username,
            "ip", clientIp,
            "timestamp", Instant.now()
        ));
    }
    
    /**
     * Handle scanning attack
     */
    private void handleScanningAttack(String clientIp) {
        log.error("Scanning attack detected - IP: {}", clientIp);
        
        blockIpAddress(clientIp, "Scanning attack detected", Duration.ofHours(24));
        
        sendSecurityAlert("Scanning Attack", Map.of(
            "ip", clientIp,
            "timestamp", Instant.now()
        ));
    }
    
    /**
     * Analyze access patterns for anomalies
     */
    private void analyzeAccessPatterns(String clientIp) {
        List<Instant> accesses = ipAccessPatterns.get(clientIp);
        if (accesses == null || accesses.size() < MIN_ACCESSES_FOR_ANALYSIS) {
            return;
        }
        
        Instant cutoff = Instant.now().minus(Duration.ofMinutes(5));
        accesses.removeIf(instant -> instant.isBefore(cutoff));
        
        Instant oneMinuteAgo = Instant.now().minus(Duration.ofMinutes(1));
        long recentCount = accesses.stream()
            .filter(instant -> instant.isAfter(oneMinuteAgo))
            .count();
        
        if (recentCount > RAPID_ACCESS_THRESHOLD) {
            log.warn("Rapid access detected - IP: {}, Count: {}", clientIp, recentCount);
            handleRapidAccess(clientIp, recentCount);
        }
    }
    
    /**
     * Handle rapid access pattern
     */
    private void handleRapidAccess(String clientIp, long count) {
        log.error("DDoS-like behavior detected - IP: {}, Request count: {}", clientIp, count);
        
        blockIpAddress(clientIp, "DDoS-like behavior", Duration.ofHours(1));
        
        sendSecurityAlert("DDoS Pattern Detected", Map.of(
            "ip", clientIp,
            "requestCount", count,
            "timestamp", Instant.now()
        ));
    }
    
    /**
     * Update threat metrics
     */
    private void updateThreatMetrics(String clientIp, ThreatType type) {
        threatMetrics.computeIfAbsent(clientIp, k -> new ThreatMetrics())
            .recordThreat(type);
    }
    
    /**
     * Send security alert
     */
    private void sendSecurityAlert(String alertType, Map<String, Object> details) {
        // In production, this would integrate with alerting systems
        log.error("SECURITY ALERT - Type: {}, Details: {}", alertType, details);
        
        // Publish event for monitoring systems
        eventPublisher.publishEvent(new SecurityAlertEvent(alertType, details, Instant.now()));
    }
    
    /**
     * Scheduled cleanup of old threat data
     */
    @Scheduled(fixedDelay = 300000) // Every 5 minutes
    public void cleanupOldData() {
        // Cleanup in-memory data
        Instant cutoff = Instant.now().minus(Duration.ofHours(1));
        
        ipAccessPatterns.entrySet().removeIf(entry -> {
            List<Instant> accesses = entry.getValue();
            accesses.removeIf(instant -> instant.isBefore(cutoff));
            return accesses.isEmpty();
        });
        
        // Cleanup old metrics
        threatMetrics.entrySet().removeIf(entry -> 
            entry.getValue().getLastUpdate().isBefore(cutoff));
    }
    
    /**
     * Get current threat level
     */
    public ThreatLevel getCurrentThreatLevel() {
        long blockedIps = redisTemplate.keys(BLOCKED_IP_PREFIX + "*").size();
        long recentThreats = threatMetrics.values().stream()
            .filter(m -> m.getLastUpdate().isAfter(Instant.now().minus(Duration.ofMinutes(10))))
            .count();
        
        if (blockedIps > MIN_BLOCKED_IPS_CRITICAL || recentThreats > MIN_RECENT_THREATS_CRITICAL) {
            return ThreatLevel.CRITICAL;
        } else if (blockedIps > MIN_BLOCKED_IPS_HIGH || recentThreats > MIN_RECENT_THREATS_HIGH) {
            return ThreatLevel.HIGH;
        } else if (blockedIps > MIN_BLOCKED_IPS_MEDIUM || recentThreats > MIN_RECENT_THREATS_MEDIUM) {
            return ThreatLevel.MEDIUM;
        } else if (blockedIps > 0 || recentThreats > 0) {
            return ThreatLevel.LOW;
        }
        
        return ThreatLevel.NORMAL;
    }
    
    /**
     * Threat types
     */
    public enum ThreatType {
        AUTH_FAILURE,
        UNAUTHORIZED_ACCESS,
        SUSPICIOUS_ACTIVITY,
        BRUTE_FORCE,
        CREDENTIAL_STUFFING,
        SCANNING,
        DDOS,
        IP_BLOCKED
    }
    
    /**
     * Threat levels
     */
    public enum ThreatLevel {
        NORMAL, LOW, MEDIUM, HIGH, CRITICAL
    }
    
    /**
     * Threat metrics for tracking
     */
    @Data
    private static class ThreatMetrics {
        private final Map<ThreatType, AtomicInteger> threatCounts = new ConcurrentHashMap<>();
        private Instant lastUpdate = Instant.now();
        
        public void recordThreat(ThreatType type) {
            threatCounts.computeIfAbsent(type, k -> new AtomicInteger()).incrementAndGet();
            lastUpdate = Instant.now();
        }
    }
    
    /**
     * Security threat event
     */
    @Data
    @AllArgsConstructor
    public static class SecurityThreatEvent {
        private final String source;
        private final ThreatType type;
        private final String details;
        private final Instant timestamp;
    }
    
    /**
     * Security alert event
     */
    @Data
    @AllArgsConstructor
    public static class SecurityAlertEvent {
        private final String alertType;
        private final Map<String, Object> details;
        private final Instant timestamp;
    }
} 