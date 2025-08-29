package com.bmi.bot.gateway.common.config;

import com.bmi.common.constant.SecurityConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.Arrays;

/**
 * Security Configuration Helper
 * Provides clean, scalable, and reusable security configurations
 * Eliminates code duplication and ensures consistency
 */
@Slf4j
public class SecurityConfigHelper {

    // Custom session cookie name for security through obscurity
    public static final String CUSTOM_SESSION_COOKIE_NAME = "MAYAPADA_SESSION";
    
    // Domain validation for session security
    public static final String[] ALLOWED_DOMAINS = {
        "mayapada.co.id",
        "mayapada.com",
        "localhost",
        "127.0.0.1"
    };

    /**
     * Apply common security headers to all filter chains
     * Implements OWASP Top 10 security headers
     * 
     * @param http HttpSecurity builder
     * @return configured HttpSecurity
     */
    public static HttpSecurity applyCommonSecurityHeaders(HttpSecurity http) throws Exception {
        return http
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.deny())
                .httpStrictTransportSecurity(hsts -> hsts
                    .maxAgeInSeconds(31536000)
                    .preload(true))
                .referrerPolicy(referrerPolicy -> referrerPolicy
                    .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .xssProtection(xss -> xss
                    .headerValue(XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK))
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; frame-ancestors 'none';"))
                .permissionsPolicy(permissions -> permissions
                    .policy("geolocation=(), microphone=(), camera=()")));
    }

    /**
     * Apply common CORS configuration
     * 
     * @param http HttpSecurity builder
     * @return configured HttpSecurity
     */
    public static HttpSecurity applyCommonCors(HttpSecurity http) throws Exception {
        return http.cors(cors -> cors.configurationSource(corsConfigurationSource()));
    }

    /**
     * Apply common exception handling
     * 
     * @param http HttpSecurity builder
     * @param context context for logging (e.g., "Admin API", "BOT API")
     * @return configured HttpSecurity
     */
    public static HttpSecurity applyCommonExceptionHandling(HttpSecurity http, String context) throws Exception {
        return http.exceptionHandling(exceptionHandling -> exceptionHandling
            .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            .accessDeniedHandler((request, response, accessDeniedException) -> {
                log.warn("{} access denied for IP: {} - User: {} - Path: {} - Error: {}", 
                    context,
                    getClientIpAddress(request), 
                    request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous",
                    request.getRequestURI(), 
                    accessDeniedException.getMessage());
                
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.setContentType("application/json");
                response.getWriter().write(String.format(
                    "{\"error\":\"Access denied\",\"context\":\"%s\",\"timestamp\":\"%s\"}", 
                    context, 
                    java.time.Instant.now()));
            }));
    }

    /**
     * Apply common session management with custom cookie name
     * 
     * @param http HttpSecurity builder
     * @param policy session creation policy
     * @return configured HttpSecurity
     */
    public static HttpSecurity applyCommonSessionManagement(HttpSecurity http, SessionCreationPolicy policy) throws Exception {
        if (policy == SessionCreationPolicy.STATELESS) {
            return http.sessionManagement(session -> session.sessionCreationPolicy(policy));
        } else {
            return http.sessionManagement(session -> session
                .sessionCreationPolicy(policy)
                .maximumSessions(SecurityConstants.MAX_SESSIONS_PER_USER)
                .expiredUrl("/api/v1/auth/login?expired")
                .maxSessionsPreventsLogin(true));
        }
    }

    /**
     * Apply HTTPS requirement
     * 
     * @param http HttpSecurity builder
     * @return configured HttpSecurity
     */
    public static HttpSecurity applyHttpsRequirement(HttpSecurity http) throws Exception {
        return http.requiresChannel(channel -> channel.anyRequest().requiresSecure());
    }

    /**
     * Apply CSRF configuration
     * 
     * @param http HttpSecurity builder
     * @param enabled whether CSRF should be enabled
     * @return configured HttpSecurity
     */
    public static HttpSecurity applyCsrfConfig(HttpSecurity http, boolean enabled) throws Exception {
        if (enabled) {
            return http.csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/v1/auth/login"));
        } else {
            return http.csrf(AbstractHttpConfigurer::disable);
        }
    }

    /**
     * Create CORS configuration source
     * 
     * @return CORS configuration source
     */
    public static CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Strict origin control for production
        configuration.setAllowedOriginPatterns(Arrays.asList(SecurityConstants.ALLOWED_ORIGINS));
        configuration.setAllowedMethods(Arrays.asList(SecurityConstants.ALLOWED_METHODS));
        configuration.setAllowedHeaders(Arrays.asList(SecurityConstants.ALLOWED_HEADERS));
        configuration.setExposedHeaders(Arrays.asList(
            "X-Total-Count", "X-Page-Number", "X-Page-Size", 
            "X-Request-ID", "X-Correlation-ID"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(Duration.ofSeconds(SecurityConstants.CORS_MAX_AGE));
        
        // Additional security measures
        configuration.setAllowedOriginPatterns(Arrays.asList(
            "https://*.mayapada.co.id", 
            "https://*.mayapada.com",
            "https://localhost:*",
            "https://127.0.0.1:*"));
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Get client IP address from request
     * Handles proxy headers and load balancer scenarios
     * 
     * @param request HTTP request
     * @return client IP address
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        String xClientIp = request.getHeader("X-Client-IP");
        if (xClientIp != null && !xClientIp.isEmpty() && !"unknown".equalsIgnoreCase(xClientIp)) {
            return xClientIp;
        }
        
        return request.getRemoteAddr();
    }

    /**
     * Validate domain for session security
     * 
     * @param domain domain to validate
     * @return true if domain is allowed
     */
    public static boolean isValidDomain(String domain) {
        if (domain == null || domain.isEmpty()) {
            return false;
        }
        
        for (String allowedDomain : ALLOWED_DOMAINS) {
            if (domain.equals(allowedDomain) || domain.endsWith("." + allowedDomain)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * Generate unique request ID for tracking
     * 
     * @return request ID
     */
    private static String generateRequestId() {
        return "req_" + System.currentTimeMillis() + "_" + Thread.currentThread().threadId();
    }

    /**
     * Generate correlation ID for request tracing
     * 
     * @return correlation ID
     */
    private static String generateCorrelationId() {
        return "corr_" + java.util.UUID.randomUUID().toString().substring(0, 8);
    }
} 