package com.biomedilab.gateway.common.config;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.web.context.request.RequestContextListener;

 

/**
 * Session Configuration
 * Provides custom session management with enhanced security
 * - Custom cookie names for security through obscurity
 * - Domain validation for session security
 * - Session lifecycle management
 */
@Slf4j
@Configuration
public class SessionConfig {

    /**
     * Custom cookie serializer for session cookies
     * Uses custom cookie names and enhanced security settings
     */
    @Bean
    public CookieSerializer cookieSerializer() {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        
        // Custom cookie name for security through obscurity
        serializer.setCookieName(SecurityConfigHelper.CUSTOM_SESSION_COOKIE_NAME);
        
        // Enhanced security settings
        serializer.setCookiePath("/");
        serializer.setDomainNamePattern("^.+?\\.(\\w+\\.[a-z]{2,})$"); // Domain pattern validation
        serializer.setCookieMaxAge(3600); // 1 hour
        serializer.setUseHttpOnlyCookie(true);
        serializer.setUseSecureCookie(true);
        serializer.setSameSite("Strict");
        
        log.info("Configured custom cookie serializer with name: {}", SecurityConfigHelper.CUSTOM_SESSION_COOKIE_NAME);
        return serializer;
    }

    /**
     * Request context listener for session management
     * Ensures proper request context for session operations
     */
    @Bean
    public RequestContextListener requestContextListener() {
        return new RequestContextListener();
    }

    /**
     * Session listener for monitoring and security
     * Tracks session lifecycle events
     */
    @Bean
    public ServletListenerRegistrationBean<HttpSessionListener> sessionListener() {
        return new ServletListenerRegistrationBean<>(new CustomHttpSessionListener());
    }

    /**
     * Spring Security SessionRegistry bean used by concurrent session control.
     */
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    /**
     * Publishes HttpSession lifecycle events to Spring Security so that
     * SessionRegistry stays in sync with session creation/destruction.
     */
    @Bean
    public ServletListenerRegistrationBean<HttpSessionEventPublisher> httpSessionEventPublisher() {
        return new ServletListenerRegistrationBean<>(new HttpSessionEventPublisher());
    }

    

    /**
     * Custom HTTP Session Listener
     * Provides enhanced session monitoring and security
     */
    public static class CustomHttpSessionListener implements HttpSessionListener {

        @Override
        public void sessionCreated(HttpSessionEvent se) {
            String sessionId = se.getSession().getId();
            String remoteAddr = getRemoteAddress(se.getSession());
            
            log.info("Session created - ID: {} - Remote IP: {} - Time: {}", 
                sessionId, remoteAddr, java.time.Instant.now());
            
            // Validate session ID format
            if (!SecurityConfigHelper.isValidDomain(remoteAddr)) {
                log.warn("Session created from potentially unauthorized source: {}", remoteAddr);
            }
        }

        @Override
        public void sessionDestroyed(HttpSessionEvent se) {
            String sessionId = se.getSession().getId();
            String remoteAddr = getRemoteAddress(se.getSession());
            
            log.info("Session destroyed - ID: {} - Remote IP: {} - Time: {}", 
                sessionId, remoteAddr, java.time.Instant.now());
        }

        /**
         * Get remote address from session
         * 
         * @param session HTTP session
         * @return remote address
         */
        private String getRemoteAddress(jakarta.servlet.http.HttpSession session) {
            try {
                // Try to get remote address from session attributes
                Object remoteAddr = session.getAttribute("REMOTE_ADDRESS");
                if (remoteAddr != null) {
                    return remoteAddr.toString();
                }
                
                // Fallback to session ID analysis
                return "unknown";
            } catch (Exception e) {
                log.debug("Could not determine remote address for session: {}", session.getId());
                return "unknown";
            }
        }
    }
} 