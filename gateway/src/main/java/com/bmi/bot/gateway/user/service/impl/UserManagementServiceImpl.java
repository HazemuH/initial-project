package com.bmi.bot.gateway.user.service.impl;

import com.bmi.bot.gateway.auth.dto.UserProfileResponse;
import com.bmi.bot.gateway.auth.entity.SuperadminUser;
import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.entity.UserSession;
import com.bmi.bot.gateway.auth.repository.SuperadminUserRepository;
import com.bmi.bot.gateway.auth.repository.UserRepository;
import com.bmi.bot.gateway.auth.repository.UserSessionRepository;
import com.bmi.bot.gateway.auth.service.LdapService;
import com.bmi.bot.gateway.common.exception.BusinessException;
import com.bmi.bot.gateway.user.dto.CreateUserRequest;
import com.bmi.bot.gateway.user.dto.UpdateUserRequest;
import com.bmi.bot.gateway.user.dto.UserSessionResponse;
import com.bmi.bot.gateway.user.exception.UserErrorCode;
import com.bmi.bot.gateway.user.service.UserManagementService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.util.BeanCopyUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for user management operations
 * Provides CRUD operations and business logic for user entities
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserManagementServiceImpl implements UserManagementService {
    
    private final UserRepository userRepository;
    private final SuperadminUserRepository superadminUserRepository;
    private final UserSessionRepository userSessionRepository;
    private final LdapService ldapService;
    private final EntitySpecificationBuilder<User> specificationBuilder;
    
    @Override
    public User create(CreateUserRequest request) {
        Assert.notNull(request, "CreateUserRequest cannot be null");
        Assert.hasText(request.getUsername(), "Username cannot be empty");

        return createInternal(
            request.getUsername(),
            request.getEmail(),
            request.getFullName(),
            request.getDepartment(),
            request.getEmployeeId(),
            request.getLdapDn()
        );
    }
    
    @Override
    public User create(User entity) {
        Assert.notNull(entity, "User entity cannot be null");
        Assert.hasText(entity.getUsername(), "Username cannot be empty");

        return createInternal(
            entity.getUsername(),
            entity.getEmail(),
            entity.getFullName(),
            entity.getDepartment(),
            entity.getEmployeeId(),
            entity.getLdapDn()
        );
    }
    
    @Override
    public User update(User user, UpdateUserRequest request) {
        Assert.notNull(user, "User cannot be null");
        Assert.notNull(request, "UpdateUserRequest cannot be null");
        
        log.info("Updating user with ID: {}", user.getId());
        
        // Use BeanCopyUtil to copy non-null properties safely
        BeanCopyUtil.copyPropertiesExcludeNull(request, user);
        
        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with ID: {}", updatedUser.getId());
        
        return updatedUser;
    }
    
    @Override
    public User update(User oldEntity, User newEntity) {
        Assert.notNull(oldEntity, "Old entity cannot be null");
        Assert.notNull(newEntity, "New entity cannot be null");

        UpdateUserRequest req = new UpdateUserRequest();
        BeanCopyUtil.copyPropertiesExcludeNull(newEntity, req);
        return update(oldEntity, req);
    }
    
    @Override
    public void delete(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Deleting user with ID: {}", user.getId());
        
        // Invalidate all user sessions before deletion
        invalidateAllUserSessions(user);
        
        userRepository.deleteById(user.getId());
        log.info("User deleted successfully with ID: {}", user.getId());
    }
    
    @Override
    public void delete(String id) {
        Assert.hasText(id, "User ID cannot be empty");

        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException(
                "User not found with ID: " + id,
                UserErrorCode.USER_NOT_FOUND.name(),
                HttpStatus.NOT_FOUND
            ));
        delete(user);
    }
    
    @Override
    public Page<User> findAll(Criteria criteria, Pageable pageable) {
        Assert.notNull(pageable, "Pageable cannot be null");
        
        return userRepository.findAll(criteria.toSpecification(specificationBuilder), pageable);
    }
    
    @Override
    public Optional<User> findById(String id) {
        Assert.hasText(id, "User ID cannot be empty");
        

        return userRepository.findById(id);
    }
    
    @Override
    public void activate(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Activating user with ID: {}", user.getId());
        
        user.setIsActive(true);
        user.setIsLocked(false);
        user.setFailedAttempts(0);
        
        userRepository.save(user);
        log.info("User activated successfully with ID: {}", user.getId());
    }
    
    @Override
    public void deactivate(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Deactivating user with ID: {}", user.getId());
        
        user.setIsActive(false);
        
        // Invalidate all user sessions when deactivating
        invalidateAllUserSessions(user);
        
        userRepository.save(user);
        log.info("User deactivated successfully with ID: {}", user.getId());
    }
    
    @Override
    public void unlock(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Unlocking user with ID: {}", user.getId());
        
        user.setIsLocked(false);
        user.setFailedAttempts(0);
        
        userRepository.save(user);
        log.info("User unlocked successfully with ID: {}", user.getId());
    }
    
    @Override
    public List<UserSessionResponse> getUserSessions(User user) {
        Assert.notNull(user, "User cannot be null");
        

        
        List<UserSession> sessions = userSessionRepository.findByUser_IdAndIsActiveTrue(user.getId());
        
        return sessions.stream()
            .map(this::mapToUserSessionResponse)
            .collect(Collectors.toList());
    }
    
    @Override
    public void invalidateUserSession(String sessionId) {
        Assert.hasText(sessionId, "Session ID cannot be empty");
        
        log.info("Invalidating user session: {}", sessionId);
        userSessionRepository.invalidateSession(sessionId);
        log.info("User session invalidated successfully: {}", sessionId);
    }
    
    @Override
    public void invalidateAllUserSessions(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Invalidating all sessions for user with ID: {}", user.getId());
        userSessionRepository.invalidateAllSessionsForUser(user.getId());
        log.info("All sessions invalidated successfully for user with ID: {}", user.getId());
    }
    
    @Override
    public void cleanupExpiredSessions() {
        log.info("Starting cleanup of expired sessions");
        
        LocalDateTime now = LocalDateTime.now();
        userSessionRepository.cleanupExpiredSessions(now);
        
        log.info("Expired sessions cleanup completed at: {}", now);
    }

    @Override
    public UserProfileResponse getCurrentUserProfile(String username) {
        Assert.hasText(username, "Username cannot be empty");

        // First check if it's a superadmin user
        Optional<SuperadminUser> superadminOpt = superadminUserRepository.findByUsername(username);
        if (superadminOpt.isPresent()) {
            SuperadminUser superadmin = superadminOpt.get();
            return UserProfileResponse.builder()
                .id(superadmin.getId())
                .username(superadmin.getUsername())
                .email(superadmin.getEmail())
                .fullName(superadmin.getFullName())
                .department("System Administration") // Default for superadmin
                .employeeId("SUPERADMIN") // Default for superadmin
                .isActive(superadmin.getAccountStatus().name().equals("ACTIVE"))
                .lastActivity(superadmin.getLastLoginAt() != null ? superadmin.getLastLoginAt().toString() : null)
                .build();
        }

        // If not superadmin, check regular users
        User user = userRepository.findByUsernameAndIsActiveTrue(username)
            .orElseThrow(() -> new BusinessException(
                "User not found: " + username,
                UserErrorCode.USER_NOT_FOUND.name(),
                HttpStatus.NOT_FOUND
            ));

        return UserProfileResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .department(user.getDepartment())
            .employeeId(user.getEmployeeId())
            .isActive(user.getIsActive())
            .lastActivity(user.getLastActivity() != null ? user.getLastActivity().toString() : null)
            .build();
    }
    
    /**
     * Map UserSession entity to UserSessionResponse DTO
     * 
     * @param session UserSession entity
     * @return UserSessionResponse DTO
     */
    private UserSessionResponse mapToUserSessionResponse(UserSession session) {
        Assert.notNull(session, "UserSession cannot be null");
        
        return UserSessionResponse.builder()
            .sessionId(session.getId())
            .username(session.getUser().getUsername())
            .userDisplayName(session.getUser().getFullName())
            .clientIp(session.getIpAddress())
            .userAgent(session.getUserAgent())
            .loginAt(session.getLoginTime())
            .lastActivityAt(session.getLastActivity())
            .expiresAt(session.getExpiresAt())
            .isActive(session.getIsActive())
            .build();
    }

    private User createInternal(
        String username,
        String email,
        String fullName,
        String department,
        String employeeId,
        String ldapDn
    ) {
        log.info("Creating new user with username: {}", username);

        if (userRepository.existsByUsername(username)) {
            log.warn("Username already exists: {}", username);
            throw new BusinessException("Username already exists: " + username, UserErrorCode.USERNAME_CONFLICT.name(), HttpStatus.CONFLICT);
        }

        if (ldapService.searchUserByUsername(username).isEmpty()) {
            log.warn("Username does not exist in LDAP: {}", username);
            throw new BusinessException("Username does not exist in LDAP: " + username, UserErrorCode.USERNAME_NOT_IN_LDAP.name(), HttpStatus.UNPROCESSABLE_ENTITY);
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(fullName);
        user.setDepartment(department);
        user.setEmployeeId(employeeId);
        user.setLdapDn(ldapDn);
        user.setIsActive(Boolean.TRUE);
        user.setIsLocked(Boolean.FALSE);
        user.setFailedAttempts(0);

        User createdUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", createdUser.getId());
        return createdUser;
    }
} 