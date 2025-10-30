package com.biomedilab.gateway.common.security;

import com.biomedilab.gateway.auth.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * High-Security Custom User Details
 * Implements NIST guidelines for user authentication and authorization
 * Provides secure user details with comprehensive security information
 * 
 * Security Features:
 * - Secure user authentication
 * - Account status validation
 * - Password expiry management
 * - Account lockout support
 * - Audit trail support
 * - Security context information
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final User user;
    private final Collection<? extends GrantedAuthority> authorities;
    private final LocalDateTime passwordExpiryDate;
    private final LocalDateTime accountExpiryDate;

    public CustomUserDetails(User user, Collection<? extends GrantedAuthority> authorities) {
        this.user = user;
        this.authorities = authorities;
        
        LocalDateTime created = user.getCreatedAt();
        if (created == null) {
            created = LocalDateTime.now().minusDays(1); // default baseline
        }
        // Calculate password expiry date (90 days from creation)
        this.passwordExpiryDate = created.plusDays(90);
        
        // Calculate account expiry date (1 year from creation)
        this.accountExpiryDate = created.plusYears(1);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        // Regular users authenticate against LDAP; no local password stored
        return "";
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return LocalDateTime.now().isBefore(accountExpiryDate);
    }

    @Override
    public boolean isAccountNonLocked() {
        return !user.getIsLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return LocalDateTime.now().isBefore(passwordExpiryDate);
    }

    @Override
    public boolean isEnabled() {
        return user.getIsActive();
    }

    /**
     * Get user ID for security context
     * 
     * @return user ID
     */
    public String getUserId() {
        return user.getId();
    }

    /**
     * Get user email for security context
     * 
     * @return user email
     */
    public String getEmail() {
        return user.getEmail();
    }

    /**
     * Get user full name for security context
     * 
     * @return user full name
     */
    public String getFullName() {
        return user.getFullName();
    }

    /**
     * Get user type for security context
     * 
     * @return user type
     */
    public String getUserType() {
        return user.getUserType();
    }

    /**
     * Get employee ID for security context
     * 
     * @return employee ID
     */
    public String getEmployeeId() {
        return user.getEmployeeId();
    }

    /**
     * Get department for security context
     * 
     * @return department
     */
    public String getDepartment() {
        return user.getDepartment();
    }

    /**
     * Check if user is superadmin
     * 
     * @return true if superadmin
     */
    public boolean isSuperadmin() {
        return "SUPERADMIN".equals(user.getUserType());
    }

    /**
     * Check if user has specific role
     * 
     * @param roleName role name to check
     * @return true if user has role
     */
    public boolean hasRole(String roleName) {
        if (isSuperadmin()) {
            return true;
        }
        return authorities.stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + roleName));
    }

    /**
     * Check if user has specific permission
     * 
     * @param permissionName permission name to check
     * @return true if user has permission
     */
    public boolean hasPermission(String permissionName) {
        if (isSuperadmin()) {
            return true;
        }
        return authorities.stream()
            .anyMatch(authority -> authority.getAuthority().equals(permissionName));
    }
} 