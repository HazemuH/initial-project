package com.bmi.bot.gateway.common.security;

import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.entity.SuperadminUser;
import com.bmi.bot.gateway.auth.repository.UserRepository;
import com.bmi.bot.gateway.auth.repository.SuperadminUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * High-Security Custom User Details Service
 * Implements NIST guidelines for user authentication and authorization
 * Provides secure user details loading with role and permission mapping
 * 
 * Security Features:
 * - Secure user authentication
 * - Role-based access control (RBAC)
 * - Permission-based authorization
 * - Account status validation
 * - Audit logging
 * - Security event tracking
 */
@Slf4j
@Service
@Primary
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final SuperadminUserRepository superadminUserRepository;

    /**
     * Load user details by username
     * Implements secure user authentication with comprehensive validation
     * 
     * @param username the username to load
     * @return UserDetails with roles and permissions
     * @throws UsernameNotFoundException if user not found or account is disabled
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            if (username == null) {
                throw new UsernameNotFoundException("Username is required");
            }
            String normalizedUsername = username.trim();
            if (normalizedUsername.isEmpty()) {
                throw new UsernameNotFoundException("Username is required");
            }
            log.debug("Loading user details for username: {}", normalizedUsername);

            // Route to superadmin repository if username exists there
            if (superadminUserRepository.existsByUsername(normalizedUsername)) {
                return loadSuperadmin(normalizedUsername);
            }
            
            User user = userRepository.findByUsernameAndIsActiveTrue(normalizedUsername)
                .orElseThrow(() -> {
                    log.warn("User not found or inactive: {}", normalizedUsername);
                    return new UsernameNotFoundException("User not found or inactive: " + normalizedUsername);
                });

            // Validate user account status
            if (!user.getIsActive()) {
                log.warn("User account is disabled: {}", username);
                throw new UsernameNotFoundException("User account is disabled: " + username);
            }

            if (user.getIsLocked()) {
                log.warn("User account is locked: {}", username);
                throw new UsernameNotFoundException("User account is locked: " + username);
            }

            // Build authorities from user roles and permissions
            List<SimpleGrantedAuthority> authorities = buildAuthorities(user);
            
            log.debug("Loaded user: {} with {} authorities", normalizedUsername, authorities.size());
            
            return new CustomUserDetails(user, authorities);
            
        } catch (UsernameNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error loading user details for username: {}", username, e);
            throw new UsernameNotFoundException("Error loading user details: " + username, e);
        }
    }

    private UserDetails loadSuperadmin(String username) {
        SuperadminUser su = superadminUserRepository.findByUsername(username)
            .filter(s -> s.getAccountStatus() == SuperadminUser.AccountStatus.ACTIVE)
            .orElseThrow(() -> new UsernameNotFoundException("Superadmin not found or inactive: " + username));
        return org.springframework.security.core.userdetails.User
            .withUsername(su.getUsername())
            .password(su.getPasswordHash() != null ? su.getPasswordHash() : "")
            .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_SUPERADMIN"))
            .accountLocked(su.getAccountStatus() == SuperadminUser.AccountStatus.LOCKED)
            .disabled(su.getAccountStatus() != SuperadminUser.AccountStatus.ACTIVE)
            .build();
    }

    /**
     * Build authorities from user roles and permissions
     * Implements secure role and permission mapping
     * 
     * @param user the user entity
     * @return list of granted authorities
     */
    private List<SimpleGrantedAuthority> buildAuthorities(User user) {
        // Start with a baseline role for any authenticated regular user
        List<SimpleGrantedAuthority> authorities = new java.util.ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        // Add role authorities (ROLE_<ROLENAME>) for each active assigned role
        user.getUserRoles().stream()
            .filter(ur -> ur.isActive() && ur.getRole().isActive())
            .map(ur -> new SimpleGrantedAuthority("ROLE_" + ur.getRole().getRoleName()))
            .forEach(authorities::add);

        // Add fine-grained permission authorities
        user.getUserRoles().stream()
            .filter(ur -> ur.isActive() && ur.getRole().isActive())
            .flatMap(ur -> ur.getRole().getRolePermissions().stream())
            .filter(rp -> rp.isActive() && rp.getPermission().isActive())
            .map(rp -> new SimpleGrantedAuthority(rp.getPermission().getPermissionName()))
            .forEach(authorities::add);

        return authorities.stream().distinct().collect(Collectors.toList());
    }

    /**
     * Load user details by user ID
     * Implements secure user loading for internal operations
     * 
     * @param userId the user ID to load
     * @return UserDetails with roles and permissions
     * @throws UsernameNotFoundException if user not found
     */
    public UserDetails loadUserById(String userId) throws UsernameNotFoundException {
        try {
            log.debug("Loading user details for ID: {}", userId);
            
            User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> {
                    log.warn("User not found or inactive with ID: {}", userId);
                    return new UsernameNotFoundException("User not found or inactive with ID: " + userId);
                });

            // Build authorities from user roles and permissions
            List<SimpleGrantedAuthority> authorities = buildAuthorities(user);
            
            log.debug("Loaded user with ID: {} and {} authorities", userId, authorities.size());
            
            return new CustomUserDetails(user, authorities);
            
        } catch (UsernameNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error loading user details for ID: {}", userId, e);
            throw new UsernameNotFoundException("Error loading user details for ID: " + userId, e);
        }
    }
} 