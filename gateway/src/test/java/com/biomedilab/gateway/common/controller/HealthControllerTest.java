package com.biomedilab.gateway.common.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import com.biomedilab.gateway.common.monitoring.SecurityMetrics;
import com.biomedilab.gateway.common.security.ThreatDetectionService;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Health Controller Tests")
class HealthControllerTest {

    @Mock
    private SecurityMetrics securityMetrics;

    @Mock
    private ThreatDetectionService threatDetectionService;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private ResponseService responseService;

    private HealthController healthController;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        // Mock void methods
        doNothing().when(valueOperations).set(anyString(), any(), any());
        // Mock Redis get operation to return "test" by default
        when(valueOperations.get(anyString())).thenReturn("test");
        when(responseService.<Map<String, Object>>toResponse(any(ApiResponse.class)))
            .thenAnswer(inv -> ResponseEntity.ok(inv.getArgument(0)));
        healthController = new HealthController(
            securityMetrics, 
            threatDetectionService, 
            redisTemplate, 
            responseService,
            jdbcTemplate
        );
    }

    @Test
    @DisplayName("Should return basic health status")
    void shouldReturnBasicHealthStatus() {
        ResponseEntity<ApiResponse<Map<String, Object>>> response = healthController.health();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isTrue();
        assertThat(response.getBody().getData()).containsKey("status");
        assertThat(response.getBody().getData()).containsKey("timestamp");
        assertThat(response.getBody().getData()).containsKey("service");
        assertThat(response.getBody().getData().get("status")).isEqualTo("UP");
        assertThat(response.getBody().getData().get("service")).isEqualTo("biomedilab-api-gateway");
    }

    @Test
    @DisplayName("Should return detailed health status")
    void shouldReturnDetailedHealthStatus() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class))).thenReturn(1);
        when(valueOperations.get(anyString())).thenReturn("test");
        
        ResponseEntity<ApiResponse<Map<String, Object>>> response = healthController.detailedHealth();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isTrue();
        assertThat(response.getBody().getData()).containsKey("status");
        assertThat(response.getBody().getData()).containsKey("timestamp");
        assertThat(response.getBody().getData()).containsKey("components");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> components = (Map<String, Object>) response.getBody().getData().get("components");
        assertThat(components).containsKey("database");
        assertThat(components).containsKey("redis");
        assertThat(components).containsKey("authentication");
        assertThat(components).containsKey("threatDetection");
    }

    @Test
    @DisplayName("Should return security health status")
    void shouldReturnSecurityHealthStatus() {
        when(threatDetectionService.getCurrentThreatLevel()).thenReturn(ThreatDetectionService.ThreatLevel.LOW);
        
        SecurityMetrics.SecurityMetricsSnapshot mockSnapshot = SecurityMetrics.SecurityMetricsSnapshot.builder()
            .authSuccessTotal(10.0)
            .authFailureTotal(2.0)
            .authBlockedTotal(1.0)
            .activeSessions(5)
            .maxConcurrentSessions(10)
            .threatsDetected(3.0)
            .ipsBlocked(1.0)
            .rateLimitExceeded(0.0)
            .jwtIssued(15.0)
            .jwtExpired(2.0)
            .build();
        
        when(securityMetrics.getSnapshot()).thenReturn(mockSnapshot);
        
        ResponseEntity<ApiResponse<Map<String, Object>>> response = healthController.securityHealth();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isSuccess()).isTrue();
        assertThat(response.getBody().getData()).containsKey("metrics");
        assertThat(response.getBody().getData()).containsKey("threatLevel");
        assertThat(response.getBody().getData()).containsKey("timestamp");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> metrics = (Map<String, Object>) response.getBody().getData().get("metrics");
        assertThat(metrics).containsKey("authSuccessTotal");
        assertThat(metrics).containsKey("authFailureTotal");
        assertThat(metrics).containsKey("threatsDetected");
    }

    @Test
    @DisplayName("Should handle database health check success")
    void shouldHandleDatabaseHealthCheckSuccess() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class))).thenReturn(1);
        
        ResponseEntity<ApiResponse<Map<String, Object>>> response = healthController.detailedHealth();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        Map<String, Object> components = (Map<String, Object>) response.getBody().getData().get("components");
        @SuppressWarnings("unchecked")
        Map<String, Object> database = (Map<String, Object>) components.get("database");
        assertThat(database.get("status")).isEqualTo("UP");
        assertThat(database.get("type")).isEqualTo("PostgreSQL");
    }

    @Test
    @DisplayName("Should handle database health check failure")
    void shouldHandleDatabaseHealthCheckFailure() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class)))
            .thenThrow(new RuntimeException("Connection failed"));
        
        ResponseEntity<ApiResponse<Map<String, Object>>> response = healthController.detailedHealth();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        Map<String, Object> components = (Map<String, Object>) response.getBody().getData().get("components");
        @SuppressWarnings("unchecked")
        Map<String, Object> database = (Map<String, Object>) components.get("database");
        assertThat(database.get("status")).isEqualTo("DOWN");
        assertThat(database.get("error")).isEqualTo("Connection failed");
    }

    @Test
    @DisplayName("Should handle Redis health check success")
    void shouldHandleRedisHealthCheckSuccess() {
        when(valueOperations.get(anyString())).thenReturn("test");
        
        ResponseEntity<ApiResponse<Map<String, Object>>> response = healthController.detailedHealth();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        Map<String, Object> components = (Map<String, Object>) response.getBody().getData().get("components");
        @SuppressWarnings("unchecked")
        Map<String, Object> redis = (Map<String, Object>) components.get("redis");
        assertThat(redis.get("status")).isEqualTo("UP");
        assertThat(redis.get("type")).isEqualTo("Redis");
    }

    @Test
    @DisplayName("Should handle Redis health check failure - value mismatch")
    void shouldHandleRedisHealthCheckFailureValueMismatch() {
        when(valueOperations.get(anyString())).thenReturn("different");
        
        ResponseEntity<ApiResponse<Map<String, Object>>> response = healthController.detailedHealth();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        Map<String, Object> components = (Map<String, Object>) response.getBody().getData().get("components");
        @SuppressWarnings("unchecked")
        Map<String, Object> redis = (Map<String, Object>) components.get("redis");
        assertThat(redis.get("status")).isEqualTo("DOWN");
        assertThat(redis.get("error")).isEqualTo("Value mismatch");
    }

    @Test
    @DisplayName("Should handle Redis health check failure - exception")
    void shouldHandleRedisHealthCheckFailureException() {
        doNothing().when(valueOperations).set(anyString(), any(), any());
        when(valueOperations.get(anyString())).thenThrow(new RuntimeException("Redis connection failed"));
        
        ResponseEntity<ApiResponse<Map<String, Object>>> response = healthController.detailedHealth();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        Map<String, Object> components = (Map<String, Object>) response.getBody().getData().get("components");
        @SuppressWarnings("unchecked")
        Map<String, Object> redis = (Map<String, Object>) components.get("redis");
        assertThat(redis.get("status")).isEqualTo("DOWN");
        assertThat(redis.get("error")).isEqualTo("Redis connection failed");
    }

    @Test
    @DisplayName("Should provide consistent snapshot data")
    void shouldProvideConsistentSnapshotData() {
        SecurityMetrics.SecurityMetricsSnapshot mockSnapshot = SecurityMetrics.SecurityMetricsSnapshot.builder()
            .authSuccessTotal(100.0)
            .authFailureTotal(5.0)
            .authBlockedTotal(2.0)
            .activeSessions(25)
            .maxConcurrentSessions(50)
            .threatsDetected(3.0)
            .ipsBlocked(1.0)
            .rateLimitExceeded(0.0)
            .jwtIssued(150.0)
            .jwtExpired(10.0)
            .build();
        
        when(securityMetrics.getSnapshot()).thenReturn(mockSnapshot);
        when(threatDetectionService.getCurrentThreatLevel()).thenReturn(ThreatDetectionService.ThreatLevel.LOW);
        
        ResponseEntity<ApiResponse<Map<String, Object>>> response1 = healthController.securityHealth();
        ResponseEntity<ApiResponse<Map<String, Object>>> response2 = healthController.securityHealth();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> metrics1 = (Map<String, Object>) response1.getBody().getData().get("metrics");
        @SuppressWarnings("unchecked")
        Map<String, Object> metrics2 = (Map<String, Object>) response2.getBody().getData().get("metrics");
        
        assertThat(metrics1.get("authSuccessTotal")).isEqualTo(metrics2.get("authSuccessTotal"));
        assertThat(metrics1.get("authFailureTotal")).isEqualTo(metrics2.get("authFailureTotal"));
        assertThat(metrics1.get("threatsDetected")).isEqualTo(metrics2.get("threatsDetected"));
        assertThat(metrics1.get("activeSessions")).isEqualTo(metrics2.get("activeSessions"));
    }

    @Test
    @DisplayName("Should handle different threat levels")
    void shouldHandleDifferentThreatLevels() {
        SecurityMetrics.SecurityMetricsSnapshot mockSnapshot = SecurityMetrics.SecurityMetricsSnapshot.builder()
            .authSuccessTotal(0.0)
            .authFailureTotal(0.0)
            .authBlockedTotal(0.0)
            .activeSessions(0)
            .maxConcurrentSessions(0)
            .threatsDetected(0.0)
            .ipsBlocked(0.0)
            .rateLimitExceeded(0.0)
            .jwtIssued(0.0)
            .jwtExpired(0.0)
            .build();
        
        when(securityMetrics.getSnapshot()).thenReturn(mockSnapshot);
        
        // Test different threat levels
        when(threatDetectionService.getCurrentThreatLevel()).thenReturn(ThreatDetectionService.ThreatLevel.NORMAL);
        ResponseEntity<ApiResponse<Map<String, Object>>> response1 = healthController.securityHealth();
        assertThat(response1.getBody().getData().get("threatLevel")).isEqualTo(ThreatDetectionService.ThreatLevel.NORMAL);
        
        when(threatDetectionService.getCurrentThreatLevel()).thenReturn(ThreatDetectionService.ThreatLevel.CRITICAL);
        ResponseEntity<ApiResponse<Map<String, Object>>> response2 = healthController.securityHealth();
        assertThat(response2.getBody().getData().get("threatLevel")).isEqualTo(ThreatDetectionService.ThreatLevel.CRITICAL);
    }
} 