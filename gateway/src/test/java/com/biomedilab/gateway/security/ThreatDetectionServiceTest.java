package com.biomedilab.gateway.security;

import com.biomedilab.gateway.common.security.ThreatDetectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ThreatDetectionService
 */
@ExtendWith(MockitoExtension.class)
class ThreatDetectionServiceTest {
    
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    
    @Mock
    private ApplicationEventPublisher eventPublisher;
    
    @Mock
    private ValueOperations<String, Object> valueOperations;
    
    private ThreatDetectionService threatDetectionService;
    
    @BeforeEach
    void setUp() {
        threatDetectionService = new ThreatDetectionService(redisTemplate, eventPublisher);
        
        // Set properties
        ReflectionTestUtils.setField(threatDetectionService, "threatDetectionEnabled", true);
        ReflectionTestUtils.setField(threatDetectionService, "maxFailuresPerIp", 10);
        ReflectionTestUtils.setField(threatDetectionService, "maxFailuresPerUser", 5);
        ReflectionTestUtils.setField(threatDetectionService, "blockDurationMinutes", 30);
        
        // Use lenient stubbing to avoid unnecessary stubbing exceptions
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }
    
    @Test
    @DisplayName("Should report authentication failure and detect brute force")
    void testReportAuthenticationFailureBruteForce() {
        // Given
        String username = "testuser";
        String clientIp = "192.168.1.100";
        String reason = "BadCredentials";
        
        when(valueOperations.increment(anyString())).thenReturn(10L);
        
        // When
        threatDetectionService.reportAuthenticationFailure(username, clientIp, reason);
        
        // Then
        verify(valueOperations, times(2)).increment(anyString());
        verify(redisTemplate, times(2)).expire(anyString(), any(Duration.class));
        verify(valueOperations, times(2)).set(anyString(), anyString(), any(Duration.class));
        // Only 1 SecurityThreatEvent is published for IP blocking
        verify(eventPublisher).publishEvent(isA(ThreatDetectionService.SecurityThreatEvent.class));
        // 2 SecurityAlertEvents are published: one for brute force, one for credential stuffing
        verify(eventPublisher, times(2)).publishEvent(isA(ThreatDetectionService.SecurityAlertEvent.class));
    }
    
    @Test
    @DisplayName("Should detect credential stuffing")
    void testCredentialStuffingDetection() {
        // Given
        String username = "victim";
        String clientIp = "192.168.1.100";
        
        when(valueOperations.increment("THREAT:AUTH_FAIL:IP:" + clientIp)).thenReturn(3L);
        when(valueOperations.increment("THREAT:AUTH_FAIL:USER:" + username)).thenReturn(5L);
        
        // When
        threatDetectionService.reportAuthenticationFailure(username, clientIp, "BadCredentials");
        
        // Then
        verify(valueOperations).set(eq("USER_LOCK:" + username), anyString(), any(Duration.class));
        verify(eventPublisher).publishEvent(isA(ThreatDetectionService.SecurityAlertEvent.class));
    }
    
    @Test
    @DisplayName("Should detect scanning attack")
    void testScanningAttackDetection() {
        // Given
        String clientIp = "192.168.1.100";
        String path = "/api/v1/admin/secret";
        
        when(valueOperations.increment("THREAT:UNAUTH_ACCESS:" + clientIp)).thenReturn(5L);
        
        // When
        threatDetectionService.reportUnauthorizedAccess(clientIp, path);
        
        // Then
        verify(valueOperations).set(eq("BLOCKED_IP:" + clientIp), anyString(), any(Duration.class));
        verify(eventPublisher).publishEvent(isA(ThreatDetectionService.SecurityThreatEvent.class));
    }
    
    @Test
    @DisplayName("Should check if IP is blocked")
    void testIsIpBlocked() {
        // Given
        String clientIp = "192.168.1.100";
        
        when(redisTemplate.hasKey("BLOCKED_IP:" + clientIp)).thenReturn(true);
        
        // When
        boolean isBlocked = threatDetectionService.isIpBlocked(clientIp);
        
        // Then
        assertThat(isBlocked).isTrue();
        verify(redisTemplate).hasKey("BLOCKED_IP:" + clientIp);
    }
    
    @Test
    @DisplayName("Should block IP address")
    void testBlockIpAddress() {
        // Given
        String clientIp = "192.168.1.100";
        String reason = "Brute force attack";
        Duration duration = Duration.ofMinutes(30);
        
        // When
        threatDetectionService.blockIpAddress(clientIp, reason, duration);
        
        // Then
        verify(valueOperations).set("BLOCKED_IP:" + clientIp, reason, duration);
        verify(eventPublisher).publishEvent(isA(ThreatDetectionService.SecurityThreatEvent.class));
    }
    
    @Test
    @DisplayName("Should report suspicious activity")
    void testReportSuspiciousActivity() {
        // Given
        String clientIp = "192.168.1.100";
        String activity = "SQL injection attempt";
        Map<String, Object> details = Map.of("query", "SELECT * FROM users WHERE 1=1");
        
        // When
        threatDetectionService.reportSuspiciousActivity(clientIp, activity, details);
        
        // Then - activity is tracked internally
        // Note: We can't easily verify internal state without exposing it
        // In a real scenario, we might add getter methods for testing
    }
    
    @Test
    @DisplayName("Should determine current threat level")
    void testGetCurrentThreatLevel() {
        // Given
        when(redisTemplate.keys("BLOCKED_IP:*")).thenReturn(Set.of("BLOCKED_IP:1", "BLOCKED_IP:2", "BLOCKED_IP:3"));
        
        // When
        ThreatDetectionService.ThreatLevel level = threatDetectionService.getCurrentThreatLevel();
        
        // Then
        assertThat(level).isEqualTo(ThreatDetectionService.ThreatLevel.MEDIUM);
    }
    
    @Test
    @DisplayName("Should not process when threat detection is disabled")
    void testDisabledThreatDetection() {
        // Given
        ReflectionTestUtils.setField(threatDetectionService, "threatDetectionEnabled", false);
        
        // When
        threatDetectionService.reportAuthenticationFailure("user", "192.168.1.1", "reason");
        
        // Then
        verifyNoInteractions(valueOperations);
        verifyNoInteractions(eventPublisher);
    }
} 