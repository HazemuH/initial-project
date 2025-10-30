package com.biomedilab.gateway.auth.service.impl;

import com.biomedilab.gateway.auth.service.LdapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.ContextMapper;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.Filter;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.ldap.authentication.LdapAuthenticationProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import javax.naming.directory.Attributes;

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

    @Value("${spring.ldap.base}")
    private String ldapBase;

    @Value("${LDAP_USER_SEARCH_BASE:ou=pontifex-ou,ou=APP-LDAP-OU,dc=onlinebiomedilab,dc=local}")
    private String userSearchBase;

    @Value("${LDAP_USER_SEARCH_FILTER:(cn={0})}")
    private String userSearchFilter;

    @Value("${LDAP_GROUP_SEARCH_BASE:ou=BIOMEDILAB,ou=APP-LDAP-OU,dc=onlinebiomedilab,dc=local}")
    private String groupSearchBase;

    @Value("${LDAP_GROUP_SEARCH_FILTER:(uniqueMember={0})}")
    private String groupSearchFilter;

    @Value("${LDAP_USERNAME_ATTR:cn}")
    private String usernameAttr;

    private String effectiveUserSearchBase() {
        if (userSearchBase == null || userSearchBase.isBlank()) {
            return "";
        }
        if (ldapBase != null && !ldapBase.isBlank()) {
            String suffix = "," + ldapBase;
            if (userSearchBase.endsWith(suffix)) {
                return userSearchBase.substring(0, userSearchBase.length() - suffix.length());
            }
        }
        return userSearchBase;
    }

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
            Filter filter = new EqualsFilter(usernameAttr, username);
            List<LdapUserDetails> users = ldapTemplate.search(
                effectiveUserSearchBase(),
                filter.encode(),
                (ContextMapper<LdapUserDetails>) ctx -> mapToLdapUserDetails((DirContextAdapter) ctx)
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
            Filter filter = new EqualsFilter(usernameAttr, username);
            List<LdapUserDetails> users = ldapTemplate.search(
                effectiveUserSearchBase(),
                filter.encode(),
                (ContextMapper<LdapUserDetails>) ctx -> mapToLdapUserDetails((DirContextAdapter) ctx)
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
    public Optional<LdapUserDetails> searchUserByUsername(String username) {
        try {
            log.debug("Searching for user in LDAP: {}", username);
            
            if (username == null || username.trim().isEmpty()) {
                log.warn("Cannot search for user with null or empty username");
                return Optional.empty();
            }
            
            // Create filter to search for user by username
            Filter filter = new EqualsFilter(usernameAttr, username);
            
            // Search in LDAP
            List<LdapUserDetails> users = ldapTemplate.search(
                effectiveUserSearchBase(),
                filter.encode(),
                (ContextMapper<LdapUserDetails>) ctx -> mapToLdapUserDetails((DirContextAdapter) ctx)
            );
            
            if (!users.isEmpty()) {
                LdapUserDetails userDetails = users.get(0);
                log.debug("User found in LDAP: {}", username);
                return Optional.of(userDetails);
            } else {
                log.debug("User not found in LDAP: {}", username);
                return Optional.empty();
            }
            
        } catch (Exception e) {
            log.error("Error searching for user in LDAP: {}", username, e);
            return Optional.empty();
        }
    }

    /**
     * Map LDAP attributes to LdapUserDetails
     * 
     * @param attrs LDAP attributes
     * @return LdapUserDetails object
     */
    private LdapUserDetails mapToLdapUserDetails(DirContextAdapter ctx) {
        if (ctx == null) {
            return null;
        }

        Attributes attrs = ctx.getAttributes();

        // Extract values from LDAP attributes with robust fallbacks
        String username = getAttributeValue(attrs, usernameAttr);
        if (username == null) username = getAttributeValue(attrs, "uid");
        if (username == null) username = getAttributeValue(attrs, "cn");

        String displayName = getAttributeValue(attrs, "displayName");
        if (displayName == null) {
            String givenName = getAttributeValue(attrs, "givenName");
            String sn = getAttributeValue(attrs, "sn");
            String cn = getAttributeValue(attrs, "cn");
            displayName = (givenName != null || sn != null)
                ? ((givenName != null ? givenName : "") + (sn != null ? (givenName != null ? " " : "") + sn : ""))
                : cn;
        }

        String email = getAttributeValue(attrs, "mail");
        String department = getAttributeValue(attrs, "department");
        if (department == null) department = getAttributeValue(attrs, "ou");

        String employeeId = getAttributeValue(attrs, "employeeID");
        if (employeeId == null) employeeId = getAttributeValue(attrs, "employeeNumber");

        String distinguishedName = ctx.getDn() != null ? ctx.getDn().toString() : null;
        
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