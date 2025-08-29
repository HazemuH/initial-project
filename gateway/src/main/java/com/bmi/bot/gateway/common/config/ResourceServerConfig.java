package com.bmi.bot.gateway.common.config;

import com.bmi.bot.gateway.common.security.CustomJwtAuthenticationConverter;
import com.bmi.bot.gateway.common.security.CustomAccessDeniedHandler;
import com.bmi.bot.gateway.common.security.CustomAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.List;


/**
 * High-Security Resource Server Configuration
 * Implements NIST guidelines for enterprise-grade API protection
 * Provides JWT-based resource server with RBAC enforcement
 * 
 * Security Features:
 * - JWT token validation
 * - Role-based access control (RBAC)
 * - Method-level security
 * - CORS protection
 * - Rate limiting integration
 * - Audit logging
 * - Custom error handling
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class ResourceServerConfig {

    private final CustomJwtAuthenticationConverter customJwtAuthenticationConverter;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Value("${jwt.secret:}")
    private String jwtSecret;

    @Value("${jwt.issuer:}")
    private String jwtIssuer;

    @Value("${jwt.audience:}")
    private String jwtAudience;

    // Public endpoints that don't require authentication
    private static final String[] PUBLIC_ENDPOINTS = {
        "/api/v1/auth/login",
        "/api/v1/auth/refresh",
        "/api/v1/health",
        "/api/v1/metrics",
        "/actuator/health",
        "/actuator/info",
        "/swagger-ui/**",
        "/v3/api-docs/**"
    };

    // Admin-only endpoints
    private static final String[] ADMIN_ENDPOINTS = {
        "/api/v1/admin/**",
        "/api/v1/users/**",
        "/api/v1/security-policies/**",
        "/api/v1/roles/**",
        "/api/v1/permissions/**"
    };

    /**
     * Main API security filter chain
     * Implements high-security configuration for all API endpoints
     */
    @Bean
    @Order(2)
    @Profile("!test")
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(authz -> authz
                .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                .requestMatchers(ADMIN_ENDPOINTS).hasRole("ADMIN")
                .requestMatchers("/api/v1/bot/**").hasRole("BOT_USER")
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(customJwtAuthenticationConverter)
                ))
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .authenticationEntryPoint(customAuthenticationEntryPoint)
                .accessDeniedHandler(customAccessDeniedHandler))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(SecurityConfigHelper.corsConfigurationSource()))
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.deny())
                .httpStrictTransportSecurity(hsts -> hsts
                    .maxAgeInSeconds(31536000)
                    .preload(true))
                .referrerPolicy(referrerPolicy -> referrerPolicy
                    .policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .xssProtection(xss -> xss
                    .headerValue(org.springframework.security.web.header.writers.XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK))
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; frame-ancestors 'none';"))
                .permissionsPolicy(permissions -> permissions
                    .policy("geolocation=(), microphone=(), camera=()")))
            .build();
    }

    @Bean
    @Profile({ "dev", "test" })
    public JwtDecoder devJwtDecoder() {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            log.warn("devJwtDecoder: jwt.secret is not configured; using dummy key (will fail validation)");
            return NimbusJwtDecoder.withSecretKey(new SecretKeySpec("invalid".getBytes(StandardCharsets.UTF_8), "HmacSHA256")).build();
        }
        var secretKeySpec = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKeySpec).build();

        OAuth2TokenValidator<Jwt> withIssuer = (jwt) -> {
            if (jwtIssuer != null && !jwtIssuer.isBlank() && jwtIssuer.equals(String.valueOf(jwt.getIssuer()))) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Invalid issuer", null));
        };
        OAuth2TokenValidator<Jwt> withAudience = (jwt) -> {
            List<String> aud = jwt.getAudience();
            if (jwtAudience != null && !jwtAudience.isBlank() && aud != null && aud.contains(jwtAudience)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Invalid audience", null));
        };
        OAuth2TokenValidator<Jwt> withTimestamps = JwtValidators.createDefault();
        decoder.setJwtValidator(jwt -> {
            OAuth2TokenValidatorResult r1 = withTimestamps.validate(jwt);
            if (r1.hasErrors()) return r1;
            OAuth2TokenValidatorResult r2 = withIssuer.validate(jwt);
            if (r2.hasErrors()) return r2;
            return withAudience.validate(jwt);
        });
        log.info("Configured dev JwtDecoder with HS256 secret and issuer/audience validation");
        return decoder;
    }
} 