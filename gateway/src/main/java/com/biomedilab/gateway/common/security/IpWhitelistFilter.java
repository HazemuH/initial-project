package com.biomedilab.gateway.common.security;

import com.biomedilab.gateway.common.util.SecurityUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * IP Whitelisting Filter for restricting access to trusted IP addresses
 * Supports individual IPs and CIDR notation for IP ranges
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class IpWhitelistFilter extends OncePerRequestFilter {
    
    private static final String COMMA = ",";
    private static final String CIDR_SEPARATOR = "/";
    private static final int CIDR_PARTS = 2;
    
    @Value("${security.ip.whitelist.enabled:false}")
    private boolean whitelistEnabled = false; // FORCE DISABLE FOR TESTING
    
    @Value("${security.ip.whitelist.ips:}")
    private String whitelistedIps;
    
    @Value("${security.ip.whitelist.ranges:}")
    private String whitelistedRanges;
    
    @Value("${security.ip.whitelist.exclude.paths:/actuator/health,/api/v1/public,/api/v1/users,/api/v1/auth,/api/v1/rbac}")
    private String excludedPaths;
    
    private final ThreatDetectionService threatDetectionService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // Skip if whitelisting is disabled
        if (!whitelistEnabled) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Skip for excluded paths
        String path = request.getRequestURI();
        if (isExcludedPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String clientIp = SecurityUtils.getClientIpAddress(request);
        
        if (!isWhitelisted(clientIp)) {
            log.warn("Access denied from non-whitelisted IP: {} for path: {}", clientIp, path);
            
            // Report to threat detection service
            threatDetectionService.reportUnauthorizedAccess(clientIp, path);
            
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Access denied\",\"message\":\"Your IP address is not authorized to access this resource\"}");
            return;
        }
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * Check if IP is whitelisted
     */
    private boolean isWhitelisted(String ip) {
        // Check exact IP match
        Set<String> ips = parseIpList(whitelistedIps);
        if (ips.contains(ip)) {
            return true;
        }
        
        // Check CIDR ranges
        Set<String> ranges = parseIpList(whitelistedRanges);
        for (String range : ranges) {
            if (isInCidrRange(ip, range)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Check if IP is in CIDR range
     */
    private boolean isInCidrRange(String ip, String cidr) {
        try {
            String[] parts = cidr.split(CIDR_SEPARATOR);
            if (parts.length != CIDR_PARTS) {
                return false;
            }
            
            InetAddress targetAddr = InetAddress.getByName(ip);
            InetAddress rangeAddr = InetAddress.getByName(parts[0]);
            int prefixLength = Integer.parseInt(parts[1]);
            
            byte[] targetBytes = targetAddr.getAddress();
            byte[] rangeBytes = rangeAddr.getAddress();
            
            int bytesToCheck = prefixLength / 8;
            int bitsToCheck = prefixLength % 8;
            
            // Check full bytes
            for (int i = 0; i < bytesToCheck; i++) {
                if (targetBytes[i] != rangeBytes[i]) {
                    return false;
                }
            }
            
            // Check remaining bits
            if (bitsToCheck > 0 && bytesToCheck < targetBytes.length) {
                int mask = 0xFF << (8 - bitsToCheck);
                return (targetBytes[bytesToCheck] & mask) == (rangeBytes[bytesToCheck] & mask);
            }
            
            return true;
            
        } catch (UnknownHostException | NumberFormatException e) {
            log.error("Invalid CIDR range: {}", cidr, e);
            return false;
        }
    }
    
    /**
     * Check if path is excluded from IP whitelisting
     */
    private boolean isExcludedPath(String path) {
        List<String> excluded = Arrays.asList(excludedPaths.split(COMMA));
        return excluded.stream()
            .map(String::trim)
            .anyMatch(path::startsWith);
    }
    
    /**
     * Parse comma-separated IP list
     */
    private Set<String> parseIpList(String ipList) {
        if (ipList == null || ipList.trim().isEmpty()) {
            return Set.of();
        }
        
        return Arrays.stream(ipList.split(COMMA))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toSet());
    }
} 