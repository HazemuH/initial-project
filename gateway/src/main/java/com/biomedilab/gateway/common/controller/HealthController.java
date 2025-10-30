package com.biomedilab.gateway.common.controller;

import com.biomedilab.gateway.common.monitoring.SecurityMetrics;
import com.biomedilab.gateway.common.security.ThreatDetectionService;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller
 * Provides comprehensive health status including security metrics
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Tag(name = "Health", description = "Health check endpoints")
public class HealthController {
    
    private static final String REDIS_HEALTH_KEY = "health-check";
    private static final String REDIS_TEST_VALUE = "test";
    
    private final SecurityMetrics securityMetrics;
    private final ThreatDetectionService threatDetectionService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ResponseService responseService;
    private final JdbcTemplate jdbcTemplate;
    
    @GetMapping
    @Operation(summary = "Basic health check")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", Instant.now());
        health.put("service", "biomedilab-api-gateway");
        
        return responseService.toResponse(ApiResponse.success(health, "Service is healthy"));
    }
    
    @GetMapping("/detailed")
    @Operation(summary = "Detailed health check with component status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> detailedHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", Instant.now());
        health.put("components", getComponentHealth());
        
        return responseService.toResponse(ApiResponse.success(health, "Detailed health check"));
    }
    
    @GetMapping("/security")
    @Operation(summary = "Security metrics and threat status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> securityHealth() {
        Map<String, Object> security = new HashMap<>();
        
        // Get security metrics snapshot
        SecurityMetrics.SecurityMetricsSnapshot snapshot = securityMetrics.getSnapshot();
        
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("authSuccessTotal", snapshot.getAuthSuccessTotal());
        metrics.put("authFailureTotal", snapshot.getAuthFailureTotal());
        metrics.put("authBlockedTotal", snapshot.getAuthBlockedTotal());
        metrics.put("activeSessions", snapshot.getActiveSessions());
        metrics.put("maxConcurrentSessions", snapshot.getMaxConcurrentSessions());
        metrics.put("threatsDetected", snapshot.getThreatsDetected());
        metrics.put("ipsBlocked", snapshot.getIpsBlocked());
        metrics.put("rateLimitExceeded", snapshot.getRateLimitExceeded());
        metrics.put("jwtIssued", snapshot.getJwtIssued());
        metrics.put("jwtExpired", snapshot.getJwtExpired());
        
        security.put("metrics", metrics);
        security.put("threatLevel", threatDetectionService.getCurrentThreatLevel());
        security.put("timestamp", Instant.now());
        
        return responseService.toResponse(ApiResponse.success(security, "Security health status"));
    }
    
    private Map<String, Object> getComponentHealth() {
        Map<String, Object> components = new HashMap<>();
        
        // Database health
        components.put("database", checkDatabase());
        
        // Redis health
        components.put("redis", checkRedis());
        
        // Security components
        components.put("authentication", Map.of("status", "UP"));
        
        // Threat detection with null safety
        Map<String, Object> threatDetection = new HashMap<>();
        threatDetection.put("status", "UP");
        threatDetection.put("enabled", true);
        var threatLevel = threatDetectionService.getCurrentThreatLevel();
        threatDetection.put("currentThreatLevel", threatLevel != null ? threatLevel : ThreatDetectionService.ThreatLevel.NORMAL);
        components.put("threatDetection", threatDetection);
        
        return components;
    }
    
    private Map<String, Object> checkDatabase() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "UP");
            result.put("type", "PostgreSQL");
            return result;
        } catch (Exception e) {
            log.error("Database health check failed", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "DOWN");
            result.put("error", e.getMessage() != null ? e.getMessage() : "Unknown error");
            return result;
        }
    }
    
    private Map<String, Object> checkRedis() {
        try {
            redisTemplate.opsForValue().set(REDIS_HEALTH_KEY, REDIS_TEST_VALUE, java.time.Duration.ofSeconds(1));
            String value = (String) redisTemplate.opsForValue().get(REDIS_HEALTH_KEY);
            if (REDIS_TEST_VALUE.equals(value)) {
                Map<String, Object> result = new HashMap<>();
                result.put("status", "UP");
                result.put("type", "Redis");
                return result;
            }
            Map<String, Object> result = new HashMap<>();
            result.put("status", "DOWN");
            result.put("error", "Value mismatch");
            return result;
        } catch (Exception e) {
            log.error("Redis health check failed", e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "DOWN");
            result.put("error", e.getMessage() != null ? e.getMessage() : "Unknown error");
            return result;
        }
    }
} 