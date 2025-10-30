package com.biomedilab.gateway.common.security;

import com.biomedilab.gateway.common.util.SecurityUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.PrintWriter;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Test class for IpWhitelistFilter
 */
@ExtendWith(MockitoExtension.class)
class IpWhitelistFilterTest {

    @Mock
    private ThreatDetectionService threatDetectionService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private PrintWriter printWriter;

    private IpWhitelistFilter ipWhitelistFilter;

    @BeforeEach
    void setUp() {
        ipWhitelistFilter = new IpWhitelistFilter(threatDetectionService);
    }

    @Test
    @DisplayName("Should allow request when whitelisting is disabled")
    void testWhitelistingDisabled() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", false);

        // When
        ipWhitelistFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(threatDetectionService);
    }

    @Test
    @DisplayName("Should allow request for excluded paths")
    void testExcludedPaths() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health,/api/v1/public");
        when(request.getRequestURI()).thenReturn("/actuator/health");

        // When
        ipWhitelistFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(threatDetectionService);
    }

    @Test
    @DisplayName("Should allow request from whitelisted IP")
    void testWhitelistedIp() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedIps", "192.168.1.100,10.0.0.50");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("192.168.1.100");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(threatDetectionService);
        }
    }

    @Test
    @DisplayName("Should allow request from whitelisted IP range")
    void testWhitelistedIpRange() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedRanges", "192.168.1.0/24,10.0.0.0/8");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("192.168.1.150");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(threatDetectionService);
        }
    }

    @Test
    @DisplayName("Should block request from non-whitelisted IP")
    void testNonWhitelistedIp() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedIps", "192.168.1.100,10.0.0.50");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        when(response.getWriter()).thenReturn(printWriter);
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("203.0.113.1");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(response).setContentType("application/json");
            verify(printWriter).write(anyString());
            verify(threatDetectionService).reportUnauthorizedAccess("203.0.113.1", "/api/v1/test");
            verifyNoInteractions(filterChain);
        }
    }

    @Test
    @DisplayName("Should block request from non-whitelisted IP range")
    void testNonWhitelistedIpRange() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedRanges", "192.168.1.0/24,10.0.0.0/8");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        when(response.getWriter()).thenReturn(printWriter);
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("172.16.0.1");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(response).setContentType("application/json");
            verify(printWriter).write(anyString());
            verify(threatDetectionService).reportUnauthorizedAccess("172.16.0.1", "/api/v1/test");
            verifyNoInteractions(filterChain);
        }
    }

    @Test
    @DisplayName("Should handle localhost IP correctly")
    void testLocalhostIp() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedIps", "127.0.0.1,::1");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("127.0.0.1");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(threatDetectionService);
        }
    }

    @Test
    @DisplayName("Should handle IPv6 addresses correctly")
    void testIpv6Addresses() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedIps", "2001:db8::1,2001:db8::2");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("2001:db8::1");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(threatDetectionService);
        }
    }

    @Test
    @DisplayName("Should handle empty whitelist configuration")
    void testEmptyWhitelistConfiguration() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedIps", "");
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedRanges", "");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        when(response.getWriter()).thenReturn(printWriter);
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("192.168.1.100");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
            verify(response).setContentType("application/json");
            verify(printWriter).write(anyString());
            verify(threatDetectionService).reportUnauthorizedAccess("192.168.1.100", "/api/v1/test");
            verifyNoInteractions(filterChain);
        }
    }

    @Test
    @DisplayName("Should handle malformed IP addresses gracefully")
    void testMalformedIpAddresses() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedIps", "invalid-ip,192.168.1.100");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("192.168.1.100");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(threatDetectionService);
        }
    }

    @Test
    @DisplayName("Should handle malformed CIDR ranges gracefully")
    void testMalformedCidrRanges() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistedRanges", "invalid-cidr,192.168.1.0/24");
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/api/v1/test");
        
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(request))
                .thenReturn("192.168.1.100");

            // When
            ipWhitelistFilter.doFilterInternal(request, response, filterChain);

            // Then
            verify(filterChain).doFilter(request, response);
            verifyNoInteractions(threatDetectionService);
        }
    }

    @Test
    @DisplayName("Should handle multiple excluded paths")
    void testMultipleExcludedPaths() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health,/api/v1/public,/swagger-ui");
        when(request.getRequestURI()).thenReturn("/swagger-ui/index.html");

        // When
        ipWhitelistFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(threatDetectionService);
    }

    @Test
    @DisplayName("Should handle exact path matching for exclusions")
    void testExactPathMatching() throws Exception {
        // Given
        ReflectionTestUtils.setField(ipWhitelistFilter, "whitelistEnabled", true);
        ReflectionTestUtils.setField(ipWhitelistFilter, "excludedPaths", "/actuator/health");
        when(request.getRequestURI()).thenReturn("/actuator/health/detailed");

        // When
        ipWhitelistFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(threatDetectionService);
    }
} 