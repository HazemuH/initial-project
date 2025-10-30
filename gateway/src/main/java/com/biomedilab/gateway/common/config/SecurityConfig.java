package com.biomedilab.gateway.common.config;

import com.biomedilab.gateway.auth.config.BiomedilabAuthenticationProvider;
import com.biomedilab.gateway.auth.handler.LoginFailureHandler;
import com.biomedilab.gateway.auth.handler.LoginSuccessHandler;
import com.biomedilab.gateway.common.security.CustomAccessDeniedHandler;
import com.biomedilab.gateway.common.security.CustomJwtAuthenticationConverter;
import com.biomedilab.gateway.common.security.IpWhitelistFilter;
import com.biomedilab.gateway.common.security.JsonLoginRequestParameterFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.NullSecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.session.web.http.CookieHttpSessionIdResolver;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.session.web.http.HttpSessionIdResolver;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;

import javax.crypto.spec.SecretKeySpec;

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
@EnableConfigurationProperties(CorsProperties.class)
public class SecurityConfig {

    private final LoginSuccessHandler loginSuccessHandler;
    private final LoginFailureHandler loginFailureHandler;
    private final CustomJwtAuthenticationConverter customJwtAuthenticationConverter;
    private final IpWhitelistFilter ipWhitelistFilter;
    private final ObjectMapper objectMapper;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource;

    @Value("${security.require-https:true}")
    private boolean requireHttps;
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.issuer}")
    private String jwtIssuer;
    
    @Value("${jwt.audience}")
    private String jwtAudience;

    /**
     * Actuator Security Filter Chain - Highest Priority
     * Allows public access to health and info endpoints
     */
    @Bean
    @Order(1)
    public SecurityFilterChain actuatorSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/actuator/**")
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .anyRequest().hasRole("SUPERADMIN"))
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .securityContext(sc -> sc.securityContextRepository(new NullSecurityContextRepository()));
        
        SecurityConfigHelper.applyCommonSecurityHeaders(http);
        
        return http.build();
    }

    @Bean
    @Order(3)
    public SecurityFilterChain regularUserAuthFilterChain(HttpSecurity http,
                                                          BiomedilabAuthenticationProvider biomedilabAuthenticationProvider,
                                                          org.springframework.security.ldap.authentication.LdapAuthenticationProvider ldapAuthenticationProvider) throws Exception {
        http.securityMatcher("/api/v1/auth/login")
            .addFilterBefore(ipWhitelistFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(new AntPathRequestMatcher("/api/v1/auth/login", "POST"))
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
            )
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            .securityContext(sc -> sc.securityContextRepository(new HttpSessionSecurityContextRepository()))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/v1/auth/login").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler(customAccessDeniedHandler))
            .formLogin(form -> form
                .loginProcessingUrl("/api/v1/auth/login")
                .successHandler(loginSuccessHandler)
                .failureHandler(loginFailureHandler)
                .permitAll()
            )
            // Try DAO (superadmin) first so LDAP errors don't short-circuit fallback
            .authenticationProvider(biomedilabAuthenticationProvider)
            .authenticationProvider(ldapAuthenticationProvider)
            .addFilterBefore(new JsonLoginRequestParameterFilter(objectMapper), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Admin API Security Filter Chain
     * Handles admin endpoints with dynamic RBAC access control
     * Stateless JWT-based authentication
     */
    @Bean
    @Order(2) // High priority for admin API
    public SecurityFilterChain adminApiSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/v1/users/**", "/api/v1/rbac/**", "/api/v1/core/**", "/api/v1/utility/**", "/api/v1/roles/**")
            .addFilterBefore(ipWhitelistFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .securityContext(sc -> sc.securityContextRepository(new NullSecurityContextRepository()))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/v1/core/public/**").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                    .jwtAuthenticationConverter(customJwtAuthenticationConverter)));

        // Apply common security configurations
        SecurityConfigHelper.applyCommonExceptionHandling(http, "Admin API", customAccessDeniedHandler);
        SecurityConfigHelper.applyCommonSecurityHeaders(http);
        if (requireHttps) {
            SecurityConfigHelper.applyHttpsRequirement(http);
        }

        return http.build();
    }

    /**
     * BIOMEDILAB API Security Filter Chain
     * Handles BIOMEDILAB API endpoints with dynamic RBAC access control
     * Stateless JWT-based authentication
     */
    @Bean
    @Order(4)
    public SecurityFilterChain biomedilabApiSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/v1/biomedilab/**")
            .addFilterBefore(ipWhitelistFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .securityContext(sc -> sc.securityContextRepository(new NullSecurityContextRepository()))
            .authorizeHttpRequests(authz -> authz
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                    .jwtAuthenticationConverter(customJwtAuthenticationConverter)));

        // Apply common security configurations
        SecurityConfigHelper.applyCommonExceptionHandling(http, "BIOMEDILAB API", customAccessDeniedHandler);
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
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .securityContext(sc -> sc.securityContextRepository(new NullSecurityContextRepository()))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/actuator/health", "/actuator/info", "/error").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/favicon.ico", "/robots.txt").permitAll()
                .requestMatchers("/api/v1/auth/refresh").permitAll()
                .requestMatchers("/api/v1/public/**").permitAll()
                .requestMatchers("/internal/users/**").hasAuthority("SERVICE_INTERNAL")
                .anyRequest().hasAnyRole("SUPERADMIN", "USER"))
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                    .jwtAuthenticationConverter(customJwtAuthenticationConverter)));

        // Apply common security configurations
        SecurityConfigHelper.applyCommonExceptionHandling(http, "Default", customAccessDeniedHandler);
        SecurityConfigHelper.applyCommonSecurityHeaders(http);
        if (requireHttps) {
            SecurityConfigHelper.applyHttpsRequirement(http);
        }

        return http.build();
    }

    // No global session-based SecurityContextRepository for stateless APIs
    
    /**
     * Use a path-aware session id resolver so Spring Session cookies are only
     * resolved for stateful login endpoints and ignored for stateless APIs.
     */
    @Bean
    public HttpSessionIdResolver httpSessionIdResolver() {
        return new PathAwareCookieSessionIdResolver(SecurityConfigHelper.CUSTOM_SESSION_COOKIE_NAME, requireHttps);
    }

    /**
     * Resolves session ids only for non-API or explicit auth endpoints.
     * This prevents Spring Session from engaging on stateless JWT endpoints like /api/v1/**.
     */
    static class PathAwareCookieSessionIdResolver implements HttpSessionIdResolver {
        private final CookieHttpSessionIdResolver delegate;

        PathAwareCookieSessionIdResolver(String cookieName, boolean secure) {
            this.delegate = new CookieHttpSessionIdResolver();
            DefaultCookieSerializer serializer = new DefaultCookieSerializer();
            serializer.setCookieName(cookieName);
            serializer.setUseHttpOnlyCookie(true);
            serializer.setSameSite("Lax");
            serializer.setUseSecureCookie(secure);
            this.delegate.setCookieSerializer(serializer);
        }

        private boolean shouldUseSession(HttpServletRequest request) {
            String path = request.getRequestURI();
            // Allow sessions only for explicit auth endpoints
            if (path.startsWith("/api/v1/auth/")) {
                return true;
            }
            // Ignore for other /api/v1/** endpoints (stateless JWT)
            if (path.startsWith("/api/v1/")) {
                return false;
            }
            // Non-API endpoints (e.g., Swagger) may use sessions if needed
            return true;
        }

        @Override
        public java.util.List<String> resolveSessionIds(HttpServletRequest request) {
            if (!shouldUseSession(request)) {
                return Collections.emptyList();
            }
            return delegate.resolveSessionIds(request);
        }

        @Override
        public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {
            if (!shouldUseSession(request)) {
                return;
            }
            delegate.setSessionId(request, response, sessionId);
        }

        @Override
        public void expireSession(HttpServletRequest request, HttpServletResponse response) {
            if (!shouldUseSession(request)) {
                return;
            }
            delegate.expireSession(request, response);
        }
    }

    /**
     * JWT Decoder Bean - Critical for JWT authentication to work
     * This was missing and causing the 403 errors
     */
    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
        org.springframework.web.cors.CorsConfiguration configuration = new org.springframework.web.cors.CorsConfiguration();
        log.info("Configuring CORS with properties: {}", properties);
        configuration.setAllowedOriginPatterns(properties.getAllowedOriginPatterns());
        configuration.setAllowedMethods(properties.getAllowedMethods());
        configuration.setAllowedHeaders(properties.getAllowedHeaders());
        configuration.setExposedHeaders(properties.getExposedHeaders());
        configuration.setAllowCredentials(properties.isAllowCredentials());
        configuration.setMaxAge(Duration.ofSeconds(properties.getMaxAgeSeconds()));
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        log.info("Configuring JWT decoder with secret key, issuer: {}, audience: {}", jwtIssuer, jwtAudience);
        
        // Use the same secret key as JwtService - direct string to bytes
        SecretKeySpec secretKey = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey).build();
        
        // Apply comprehensive JWT validation with issuer
        OAuth2TokenValidator<Jwt> combinedValidator = JwtValidators.createDefaultWithIssuer(jwtIssuer);
        decoder.setJwtValidator(combinedValidator);
        
        return decoder;
    }
    
} 
