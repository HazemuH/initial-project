package com.bmi.bot.gateway.user.service.impl;

import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.entity.UserSession;
import com.bmi.bot.gateway.auth.repository.UserRepository;
import com.bmi.bot.gateway.auth.repository.UserSessionRepository;
import com.bmi.bot.gateway.auth.service.LdapService;
import com.bmi.bot.gateway.user.dto.CreateUserRequest;
import com.bmi.bot.gateway.user.dto.UpdateUserRequest;
import com.bmi.bot.gateway.user.dto.UserSessionResponse;
import com.bmi.bot.gateway.user.service.UserManagementService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.util.BeanCopyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
@Transactional
public class UserManagementServiceImpl implements UserManagementService {
    
    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final LdapService ldapService;
    private final EntitySpecificationBuilder<User> specificationBuilder;

    @Autowired
    public UserManagementServiceImpl(
            UserRepository userRepository,
            UserSessionRepository userSessionRepository,
            LdapService ldapService,
            @Qualifier("com.bmi.bot.gateway.auth.specification.UserSpecificationBuilder") EntitySpecificationBuilder<User> specificationBuilder
    ) {
        this.userRepository = userRepository;
        this.userSessionRepository = userSessionRepository;
        this.ldapService = ldapService;
        this.specificationBuilder = specificationBuilder;
    }
    
    @Override
    public User create(CreateUserRequest request) {
        Assert.notNull(request, "CreateUserRequest cannot be null");
        Assert.hasText(request.getUsername(), "Username cannot be empty");
        
        log.info("Creating new user with username: {}", request.getUsername());
        
        // Check if username already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            log.warn("Username already exists: {}", request.getUsername());
            throw new IllegalArgumentException("Username already exists: " + request.getUsername());
        }
        
        // Validate against LDAP to check if username exists
        if (!ldapService.searchUserByUsername(request.getUsername()).isPresent()) {
            log.warn("Username does not exist in LDAP: {}", request.getUsername());
            throw new IllegalArgumentException("Username does not exist in LDAP: " + request.getUsername());
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setDepartment(request.getDepartment());
        user.setEmployeeId(request.getEmployeeId());
        user.setLdapDn(request.getLdapDn());
        user.setIsActive(true);
        user.setIsLocked(false);
        user.setFailedAttempts(0);
        
        User createdUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", createdUser.getId());
        
        return createdUser;
    }
    
    @Override
    public User create(User entity) {
        Assert.notNull(entity, "User entity cannot be null");
        Assert.hasText(entity.getUsername(), "Username cannot be empty");
        
        log.info("Creating new user with username: {}", entity.getUsername());
        
        // Check if username already exists
        if (userRepository.findByUsername(entity.getUsername()).isPresent()) {
            log.warn("Username already exists: {}", entity.getUsername());
            throw new IllegalArgumentException("Username already exists: " + entity.getUsername());
        }
        
        // Validate against LDAP to check if username exists
        if (!ldapService.searchUserByUsername(entity.getUsername()).isPresent()) {
            log.warn("Username does not exist in LDAP: {}", entity.getUsername());
            throw new IllegalArgumentException("Username does not exist in LDAP: " + entity.getUsername());
        }
        
        // Set default values if not provided
        if (entity.getIsActive() == null) {
            entity.setIsActive(true);
        }
        if (entity.getIsLocked() == null) {
            entity.setIsLocked(false);
        }
        if (entity.getFailedAttempts() == null) {
            entity.setFailedAttempts(0);
        }
        
        User createdUser = userRepository.save(entity);
        log.info("User created successfully with ID: {}", createdUser.getId());
        
        return createdUser;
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
        
        log.info("Updating user with ID: {} using entity update", oldEntity.getId());
        
        // Use BeanCopyUtil to copy non-null properties safely
        BeanCopyUtil.copyPropertiesExcludeNull(newEntity, oldEntity);
        
        User updatedUser = userRepository.save(oldEntity);
        log.info("User updated successfully with ID: {}", updatedUser.getId());
        
        return updatedUser;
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
        
        log.info("Deleting user with ID: {}", id);
        
        // Find user by ID
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            
            // Invalidate all user sessions before deletion
            invalidateAllUserSessions(user);
            
            userRepository.deleteById(id);
            log.info("User deleted successfully with ID: {}", id);
        } else {
            log.warn("User not found with ID: {}", id);
            throw new IllegalArgumentException("User not found with ID: " + id);
        }
    }
    
    @Override
    public Page<User> findAll(Criteria criteria, Pageable pageable) {
        Assert.notNull(pageable, "Pageable cannot be null");
        
        log.debug("Finding users with criteria: {} and pageable: {}", criteria, pageable);
        
        return userRepository.findAll(criteria.toSpecification(specificationBuilder), pageable);
    }
    
    @Override
    public Optional<User> findById(String id) {
        Assert.hasText(id, "User ID cannot be empty");
        
        log.debug("Finding user by ID: {}", id);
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
        
        log.debug("Getting sessions for user with ID: {}", user.getId());
        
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
    public Page<User> getAllUsers(Pageable pageable, String search) {
        log.debug("Getting all users with pagination and search: {}", search);
        
        if (search != null && !search.trim().isEmpty()) {
            Criteria criteria = Criteria.parse(search.trim());
            return userRepository.findAll(criteria.toSpecification(specificationBuilder), pageable);
        } else {
            return userRepository.findAll(pageable);
        }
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
} 