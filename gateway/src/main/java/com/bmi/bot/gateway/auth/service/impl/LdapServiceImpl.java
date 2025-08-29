package com.bmi.bot.gateway.auth.service.impl;

import com.bmi.bot.gateway.auth.service.LdapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.Filter;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.ldap.authentication.LdapAuthenticationProvider;
import org.springframework.security.ldap.userdetails.LdapUserDetailsService;
import org.springframework.stereotype.Service;

import javax.naming.directory.Attributes;
import java.util.List;

/**
 * LDAP Service Implementation
 * Handles LDAP authentication for regular users
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LdapServiceImpl implements LdapService {

    private final LdapTemplate ldapTemplate;
    private final LdapAuthenticationProvider ldapAuthenticationProvider;
    private final LdapUserDetailsService ldapUserDetailsService;

    @Value("${ldap.base}")
    private String ldapBase;

    @Value("${ldap.user-search-base}")
    private String userSearchBase;

    @Value("${ldap.user-search-filter}")
    private String userSearchFilter;

    @Value("${ldap.group-search-base}")
    private String groupSearchBase;

    @Value("${ldap.group-search-filter}")
    private String groupSearchFilter;

    @Override
    public LdapAuthenticationResult authenticateUser(String username, String password, String clientIp) {
        try {
            log.info("Authenticating user via LDAP: {} from IP: {}", username, clientIp);

            // Validate input parameters
            if (username == null || username.trim().isEmpty()) {
                log.warn("LDAP authentication failed: username is null or empty");
                return LdapAuthenticationResult.failure("Username is required", "INVALID_USERNAME");
            }

            if (password == null || password.trim().isEmpty()) {
                log.warn("LDAP authentication failed: password is null or empty for user: {}", username);
                return LdapAuthenticationResult.failure("Password is required", "INVALID_PASSWORD");
            }

            // Create authentication token
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, password);

            try {
                // Authenticate against LDAP
                Authentication authentication = ldapAuthenticationProvider.authenticate(authToken);
                
                if (authentication != null && authentication.isAuthenticated()) {
                    log.info("LDAP authentication successful for user: {} from IP: {}", username, clientIp);
                    
                    // Get user details from LDAP
                    LdapUserDetails ldapUserDetails = getUserDetails(username);
                    if (ldapUserDetails != null) {
                        return LdapAuthenticationResult.success(ldapUserDetails);
                    } else {
                        log.warn("LDAP authentication successful but failed to retrieve user details for user: {}", username);
                        return LdapAuthenticationResult.failure("Failed to retrieve user details", "USER_DETAILS_ERROR");
                    }
                } else {
                    log.warn("LDAP authentication failed for user: {} from IP: {}", username, clientIp);
                    return LdapAuthenticationResult.failure("Invalid credentials", "INVALID_CREDENTIALS");
                }

            } catch (BadCredentialsException e) {
                log.warn("LDAP authentication failed - bad credentials for user: {} from IP: {}", username, clientIp);
                return LdapAuthenticationResult.failure("Invalid username or password", "INVALID_CREDENTIALS");
            } catch (Exception e) {
                log.error("LDAP authentication error for user: {} from IP: {}", username, clientIp, e);
                return LdapAuthenticationResult.failure("LDAP authentication error", "LDAP_ERROR");
            }

        } catch (Exception e) {
            log.error("Unexpected error during LDAP authentication for user: {} from IP: {}", username, clientIp, e);
            return LdapAuthenticationResult.failure("Authentication service error", "SERVICE_ERROR");
        }
    }

    @Override
    public boolean userExists(String username) {
        try {
            log.debug("Checking if user exists in LDAP: {}", username);

            if (username == null || username.trim().isEmpty()) {
                return false;
            }

            // Search for user in LDAP
            Filter filter = new EqualsFilter("sAMAccountName", username);
            List<LdapUserDetails> users = ldapTemplate.search(
                userSearchBase,
                filter.encode(),
                (AttributesMapper<LdapUserDetails>) attrs -> mapToLdapUserDetails(attrs)
            );

            boolean exists = !users.isEmpty();
            log.debug("User {} exists in LDAP: {}", username, exists);
            return exists;

        } catch (Exception e) {
            log.error("Error checking if user exists in LDAP: {}", username, e);
            return false;
        }
    }

    @Override
    public LdapUserDetails getUserDetails(String username) {
        try {
            log.debug("Getting user details from LDAP for user: {}", username);

            if (username == null || username.trim().isEmpty()) {
                return null;
            }

            // Search for user in LDAP
            Filter filter = new EqualsFilter("sAMAccountName", username);
            List<LdapUserDetails> users = ldapTemplate.search(
                userSearchBase,
                filter.encode(),
                (AttributesMapper<LdapUserDetails>) attrs -> mapToLdapUserDetails(attrs)
            );

            if (!users.isEmpty()) {
                LdapUserDetails userDetails = users.get(0);
                log.debug("Retrieved user details from LDAP for user: {}", username);
                return userDetails;
            } else {
                log.warn("User not found in LDAP: {}", username);
                return null;
            }

        } catch (Exception e) {
            log.error("Error getting user details from LDAP for user: {}", username, e);
            return null;
        }
    }

    @Override
    public boolean testConnection() {
        try {
            log.debug("Testing LDAP connection");
            
            // Try to search with a simple filter
            Filter filter = new EqualsFilter("objectClass", "person");
            ldapTemplate.search(
                ldapBase,
                filter.encode(),
                (AttributesMapper<String>) attrs -> attrs.get("cn") != null ? attrs.get("cn").get().toString() : null
            );
            
            log.info("LDAP connection test successful");
            return true;

        } catch (Exception e) {
            log.error("LDAP connection test failed", e);
            return false;
        }
    }

    @Override
    public java.util.Optional<LdapUserDetails> searchUserByUsername(String username) {
        try {
            log.debug("Searching for user in LDAP: {}", username);
            
            if (username == null || username.trim().isEmpty()) {
                log.warn("Cannot search for user with null or empty username");
                return java.util.Optional.empty();
            }
            
            // Create filter to search for user by username
            Filter filter = new EqualsFilter("sAMAccountName", username);
            
            // Search in LDAP
            List<LdapUserDetails> users = ldapTemplate.search(
                userSearchBase,
                filter.encode(),
                (AttributesMapper<LdapUserDetails>) attrs -> mapToLdapUserDetails(attrs)
            );
            
            if (!users.isEmpty()) {
                LdapUserDetails userDetails = users.get(0);
                log.debug("User found in LDAP: {}", username);
                return java.util.Optional.of(userDetails);
            } else {
                log.debug("User not found in LDAP: {}", username);
                return java.util.Optional.empty();
            }
            
        } catch (Exception e) {
            log.error("Error searching for user in LDAP: {}", username, e);
            return java.util.Optional.empty();
        }
    }

    /**
     * Map LDAP attributes to LdapUserDetails
     * 
     * @param attrs LDAP attributes
     * @return LdapUserDetails object
     */
    private LdapUserDetails mapToLdapUserDetails(Attributes attrs) {
        if (attrs == null) {
            return null;
        }

        // Extract values from LDAP attributes
        String username = getAttributeValue(attrs, "sAMAccountName");
        String displayName = getAttributeValue(attrs, "displayName");
        String email = getAttributeValue(attrs, "mail");
        String department = getAttributeValue(attrs, "department");
        String employeeId = getAttributeValue(attrs, "employeeID");
        String distinguishedName = getAttributeValue(attrs, "distinguishedName");
        
        // Default to active if not specified
        boolean isActive = true;
        
        // Create LdapUserDetails using constructor
        return new LdapUserDetails(
            username != null ? username : "",
            displayName != null ? displayName : "",
            email != null ? email : "",
            department != null ? department : "",
            employeeId != null ? employeeId : "",
            isActive,
            distinguishedName != null ? distinguishedName : ""
        );
    }
    
    /**
     * Helper method to safely extract attribute values
     * 
     * @param attrs LDAP attributes
     * @param attrName attribute name
     * @return attribute value or null if not found
     */
    private String getAttributeValue(Attributes attrs, String attrName) {
        try {
            if (attrs.get(attrName) != null && attrs.get(attrName).get() != null) {
                return attrs.get(attrName).get().toString();
            }
        } catch (Exception e) {
            log.debug("Could not extract attribute value for {}: {}", attrName, e.getMessage());
        }
        return null;
    }
} 