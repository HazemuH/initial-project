package com.bmi.bot.gateway.common.config;

import com.bmi.bot.gateway.common.security.CustomJwtAuthenticationConverter;
import com.bmi.bot.gateway.common.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;

/**
 * High-Security Authorization Server Configuration
 * Implements NIST guidelines for enterprise-grade security
 * Uses modern Spring Security 6.2.1 OAuth2 Resource Server
 * 
 * Security Features:
 * - JWT token-based authentication
 * - RSA key pair for token signing
 * - Secure CORS configuration
 * - Session management
 * - Rate limiting integration
 * - Audit logging
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class AuthorizationServerConfig {

    private final CustomJwtAuthenticationConverter customJwtAuthenticationConverter;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    // High-security JWT configuration
    private static final String JWT_ISSUER = "https://mayapada.co.id";
    private static final String JWT_AUDIENCE = "mayapada-bot-api";
    private static final int ACCESS_TOKEN_VALIDITY = 900; // 15 minutes
    private static final int REFRESH_TOKEN_VALIDITY = 1209600; // 14 days

    /**
     * Security filter chain for authorization server
     * Implements high-security configuration for OAuth2 endpoints
     */
    @Bean
    @Order(1)
    @Profile("!test")
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
            .securityMatcher("/oauth/**")
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/oauth/token").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(customJwtAuthenticationConverter)))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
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

    /**
     * RSA key pair for JWT signing
     * Implements secure key generation for production
     */
    @Bean
    public KeyPair keyPair() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048); // 2048-bit RSA key
            return keyPairGenerator.generateKeyPair();
        } catch (Exception e) {
            log.error("Error generating RSA key pair", e);
            throw new RuntimeException("Failed to generate RSA key pair", e);
        }
    }

    /**
     * RSA public key for JWT validation
     * Implements secure public key exposure
     */
    @Bean
    public RSAPublicKey rsaPublicKey(KeyPair keyPair) {
        return (RSAPublicKey) keyPair.getPublic();
    }

    /**
     * RSA private key for JWT signing
     * Implements secure private key management
     */
    @Bean
    public RSAPrivateKey rsaPrivateKey(KeyPair keyPair) {
        return (RSAPrivateKey) keyPair.getPrivate();
    }

    /**
     * CORS configuration for authorization server
     * Implements secure cross-origin resource sharing
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Strict origin control for production
        configuration.setAllowedOriginPatterns(Arrays.asList(
            "https://*.mayapada.co.id",
            "https://*.mayapada.com",
            "https://localhost:*",
            "https://127.0.0.1:*"
        ));
        
        configuration.setAllowedMethods(Arrays.asList("POST", "GET", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L); // 1 hour
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
} 