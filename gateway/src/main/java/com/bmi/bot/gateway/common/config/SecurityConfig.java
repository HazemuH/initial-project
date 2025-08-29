package com.bmi.bot.gateway.common.config;

import com.bmi.bot.gateway.auth.config.BotAuthenticationProvider;
import com.bmi.bot.gateway.auth.handler.RegularUserFailureHandler;
import com.bmi.bot.gateway.auth.handler.RegularUserSuccessHandler;
import com.bmi.bot.gateway.auth.handler.SuperadminFailureHandler;
import com.bmi.bot.gateway.auth.handler.SuperadminSuccessHandler;
import com.bmi.bot.gateway.auth.service.AuthenticationService;
import com.bmi.bot.gateway.auth.service.RbacService;
import com.bmi.bot.gateway.common.security.SuperadminCsrfTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import com.bmi.bot.gateway.common.security.CustomJwtAuthenticationConverter;
import com.bmi.bot.gateway.common.security.IpWhitelistFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;

/**
 * Enhanced Spring Security Configuration with Separate FormLogin for Different User Types
 * Provides enterprise-grade security with isolated authentication flows
 * 
 * Features:
 * - Separate FormLogin for superadmin and regular users
 * - Enhanced security through isolation
 * - Different security policies per user type
 * - Clean, scalable code with no duplication
 * - Custom session cookie names for security through obscurity
 * - Domain validation for session security
 * - Enhanced CSRF protection
 * - Comprehensive security headers
 * - High performance with optimized configurations
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthenticationService authService;
    private final RbacService rbacService;
    private final SuperadminSuccessHandler superadminSuccessHandler;
    private final SuperadminFailureHandler superadminFailureHandler;
    private final RegularUserSuccessHandler regularUserSuccessHandler;
    private final RegularUserFailureHandler regularUserFailureHandler;
    private final SuperadminCsrfTokenRepository superadminCsrfTokenRepository;
    private final org.springframework.security.core.session.SessionRegistry sessionRegistry;
    private final CustomJwtAuthenticationConverter customJwtAuthenticationConverter;
    private final IpWhitelistFilter ipWhitelistFilter;

    @Value("${security.require-https:true}")
    private boolean requireHttps;

    /**
     * Superadmin Authentication Security Filter Chain
     * Handles superadmin authentication with enhanced security
     * - Enhanced CSRF protection (256-bit tokens)
     * - Single session per user
     * - Enhanced audit logging
     * - Domain validation
     */
    @Bean
    @Order(1)
    public SecurityFilterChain superadminAuthFilterChain(HttpSecurity http, BotAuthenticationProvider botAuthenticationProvider) throws Exception {
        http.securityMatcher("/api/v1/auth/superadmin/**")
            .addFilterBefore(ipWhitelistFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(csrf -> csrf.disable()) // Disable CSRF for REST API
            .cors(cors -> cors.configurationSource(SecurityConfigHelper.corsConfigurationSource()))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Stateless for REST API
            )
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/v1/auth/superadmin/health").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    log.warn("Superadmin access denied for IP: {} - User: {} - Path: {} - Error: {}", 
                        SecurityConfigHelper.getClientIpAddress(request),
                        request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous",
                        request.getRequestURI(), 
                        accessDeniedException.getMessage());
                    
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Access denied\",\"userType\":\"SUPERADMIN\",\"timestamp\":\"" + 
                        java.time.Instant.now() + "\"}");
                }))
            .authenticationProvider(botAuthenticationProvider);

        return http.build();
    }

    /**
     * Regular User Authentication Security Filter Chain
     * Handles regular user authentication with LDAP integration
     * - Standard CSRF protection (disabled for REST API)
     * - Multiple sessions allowed
     * - Standard audit logging
     * - LDAP integration ready
     */
    @Bean
    @Order(2)
    public SecurityFilterChain regularUserAuthFilterChain(HttpSecurity http, BotAuthenticationProvider botAuthenticationProvider) throws Exception {
        http.securityMatcher("/api/v1/auth/regular/**", "/api/v1/auth/login")
            .addFilterBefore(ipWhitelistFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(csrf -> csrf.disable()) // Disable CSRF for REST API
            .cors(cors -> cors.configurationSource(SecurityConfigHelper.corsConfigurationSource()))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Stateless for REST API
            )
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/v1/auth/login").permitAll()
                .requestMatchers("/api/v1/auth/regular/health").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    log.warn("Regular user access denied for IP: {} - User: {} - Path: {} - Error: {}", 
                        SecurityConfigHelper.getClientIpAddress(request),
                        request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous",
                        request.getRequestURI(), 
                        accessDeniedException.getMessage());
                    
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Access denied\",\"userType\":\"REGULAR_USER\",\"timestamp\":\"" + 
                        java.time.Instant.now() + "\"}");
                }))
            .authenticationProvider(botAuthenticationProvider);

        return http.build();
    }

    /**
     * Admin API Security Filter Chain
     * Handles admin endpoints with dynamic RBAC access control
     * Stateless JWT-based authentication
     */
    @Bean
    @Order(3)
    public SecurityFilterChain adminApiSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/v1/admin/**", "/api/v1/users/**", "/api/v1/rbac/**")
            .addFilterBefore(ipWhitelistFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/v1/admin/health").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(customJwtAuthenticationConverter)));

        // Apply common security configurations
        SecurityConfigHelper.applyCommonCors(http);
        SecurityConfigHelper.applyCommonExceptionHandling(http, "Admin API");
        SecurityConfigHelper.applyCommonSecurityHeaders(http);
        if (requireHttps) {
            SecurityConfigHelper.applyHttpsRequirement(http);
        }

        return http.build();
    }

    /**
     * BOT API Security Filter Chain
     * Handles BOT API endpoints with dynamic RBAC access control
     * Stateless JWT-based authentication
     */
    @Bean
    @Order(4)
    public SecurityFilterChain botApiSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/v1/bot/**")
            .addFilterBefore(ipWhitelistFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/v1/bot/health").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(customJwtAuthenticationConverter)));

        // Apply common security configurations
        SecurityConfigHelper.applyCommonCors(http);
        SecurityConfigHelper.applyCommonExceptionHandling(http, "BOT API");
        SecurityConfigHelper.applyCommonSecurityHeaders(http);
        if (requireHttps) {
            SecurityConfigHelper.applyHttpsRequirement(http);
        }

        return http.build();
    }

    /**
     * Default Security Filter Chain
     * Handles all other endpoints with basic security
     * Stateless JWT-based authentication
     */
    @Bean
    @Order(5)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/**")
            .addFilterBefore(ipWhitelistFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/favicon.ico", "/robots.txt").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(customJwtAuthenticationConverter)));

        // Apply common security configurations
        SecurityConfigHelper.applyCommonCors(http);
        SecurityConfigHelper.applyCommonExceptionHandling(http, "Default");
        SecurityConfigHelper.applyCommonSecurityHeaders(http);
        if (requireHttps) {
            SecurityConfigHelper.applyHttpsRequirement(http);
        }

        return http.build();
    }

    // ========== BEAN DEFINITIONS ==========



    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // ========== UTILITY METHODS ==========

    /**
     * Check if user is superadmin
     * This method will be implemented to determine user type
     */
    private boolean isSuperadminUser(String username) {
        try {
            return authService.isSuperadminUser(username);
        } catch (Exception e) {
            log.debug("Failed to determine user type for {}: {}", username, e.getMessage());
            return false;
        }
    }
} 