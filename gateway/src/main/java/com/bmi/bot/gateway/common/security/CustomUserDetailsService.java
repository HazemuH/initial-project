package com.bmi.bot.gateway.common.security;

import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.repository.UserRepository;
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
            log.debug("Loading user details for username: {}", username);
            
            User user = userRepository.findByUsernameAndIsActiveTrue(username)
                .orElseThrow(() -> {
                    log.warn("User not found or inactive: {}", username);
                    return new UsernameNotFoundException("User not found or inactive: " + username);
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
            
            log.debug("Loaded user: {} with {} authorities", username, authorities.size());
            
            return new CustomUserDetails(user, authorities);
            
        } catch (UsernameNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error loading user details for username: {}", username, e);
            throw new UsernameNotFoundException("Error loading user details: " + username, e);
        }
    }

    /**
     * Build authorities from user roles and permissions
     * Implements secure role and permission mapping
     * 
     * @param user the user entity
     * @return list of granted authorities
     */
    private List<SimpleGrantedAuthority> buildAuthorities(User user) {
        return user.getUserRoles().stream()
            .filter(ur -> ur.isActive() && ur.getRole().isActive())
            .flatMap(ur -> ur.getRole().getRolePermissions().stream())
            .filter(rp -> rp.isActive() && rp.getPermission().isActive())
            .map(rp -> new SimpleGrantedAuthority(rp.getPermission().getPermissionName()))
            .distinct()
            .collect(Collectors.toList());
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