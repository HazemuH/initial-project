package com.biomedilab.gateway.user.service.impl;

import com.biomedilab.gateway.auth.dto.UserProfileResponse;
import com.biomedilab.gateway.auth.entity.SuperadminUser;
import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.auth.entity.UserSession;
import com.biomedilab.gateway.auth.repository.SuperadminUserRepository;
import com.biomedilab.gateway.auth.repository.UserRepository;
import com.biomedilab.gateway.auth.repository.UserRoleRepository;
import com.biomedilab.gateway.auth.repository.UserSessionRepository;
import com.biomedilab.gateway.auth.service.LdapService;
import com.biomedilab.gateway.common.client.UtilityEmailClient;
import com.biomedilab.gateway.common.exception.BusinessException;
import com.biomedilab.gateway.rbac.service.RbacService;
import com.biomedilab.gateway.user.dto.CreateUserRequest;
import com.biomedilab.gateway.user.dto.UpdateUserRequest;
import com.biomedilab.gateway.user.dto.UserAccountStatus;
import com.biomedilab.gateway.user.dto.UserDetailResponse;
import com.biomedilab.gateway.user.dto.UserListItemResponse;
import com.biomedilab.gateway.user.dto.UserRefDto;
import com.biomedilab.gateway.user.dto.UserSessionResponse;
import com.biomedilab.gateway.user.exception.UserErrorCode;
import com.biomedilab.gateway.user.service.UserManagementService;
import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.util.BeanCopyUtil;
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
    private final UserRoleRepository userRoleRepository;
    private final LdapService ldapService;
    private final RbacService rbacService;
    private final EntitySpecificationBuilder<User> specificationBuilder;
    private final UtilityEmailClient emailClient;
    
    @Override
    public User create(CreateUserRequest request) {
        Assert.notNull(request, "CreateUserRequest cannot be null");
        Assert.hasText(request.getUsername(), "Username cannot be empty");

        return createInternal(NewUserSpec.fromRequest(request));
    }
    
    @Override
    public User create(User entity) {
        Assert.notNull(entity, "User entity cannot be null");
        Assert.hasText(entity.getUsername(), "Username cannot be empty");

        return createInternal(NewUserSpec.fromEntity(entity));
    }
    
    @Override
    public User update(User user, UpdateUserRequest request) {
        Assert.notNull(user, "User cannot be null");
        Assert.notNull(request, "UpdateUserRequest cannot be null");
        
        log.info("Updating user with ID: {}", user.getId());

        // Enforce immutability for core identity fields
        if (request.getUsername() != null && !request.getUsername().isBlank() && !request.getUsername().trim().equals(user.getUsername())) {
            throw new BusinessException("Username cannot be changed", UserErrorCode.IMMUTABLE_FIELD.name(), HttpStatus.BAD_REQUEST);
        }
        if (request.getEmail() != null && !request.getEmail().isBlank() && (user.getEmail() == null || !request.getEmail().trim().equalsIgnoreCase(user.getEmail()))) {
            throw new BusinessException("Email cannot be changed", UserErrorCode.IMMUTABLE_FIELD.name(), HttpStatus.BAD_REQUEST);
        }
        if (request.getFullName() != null && !request.getFullName().isBlank() && (user.getFullName() == null || !request.getFullName().trim().equals(user.getFullName()))) {
            throw new BusinessException("Full name cannot be changed", UserErrorCode.IMMUTABLE_FIELD.name(), HttpStatus.BAD_REQUEST);
        }

        // Copy allowed non-null fields only (exclude immutable ones)
        BeanCopyUtil.copyPropertiesExclude(request, user, "username", "email", "fullName");

        // Handle role change if provided
        if (request.getRoleId() != null && !request.getRoleId().isBlank()) {
            int deactivated = userRoleRepository.deactivateByUserId(user.getId());
            log.debug("Deactivated {} existing roles for user {}", deactivated, user.getId());
            rbacService.assignRole(user.getId(), request.getRoleId());
        }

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
        
        log.info("Soft-deleting user with ID: {}", user.getId());
        
        // Invalidate all user sessions
        invalidateAllUserSessions(user);

        // Deactivate roles
        userRoleRepository.deactivateByUserId(user.getId());

        // Mark as deleted: set inactive, locked, and append username
        user.setIsActive(false);
        user.setIsLocked(true);
        if (user.getUsername() != null && !user.getUsername().endsWith("_DELETED")) {
            user.setUsername(user.getUsername() + "_DELETED");
        }
        userRepository.save(user);
        log.info("User soft-deleted successfully with ID: {}", user.getId());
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
    public Page<UserListItemResponse> getUserList(Criteria criteria, Pageable pageable) {
        Assert.notNull(pageable, "Pageable cannot be null");
        Page<User> page = userRepository.findAll(criteria.toSpecification(specificationBuilder), pageable);
        return page.map(this::toListItem);
    }
    
    @Override
    public Optional<User> findById(String id) {
        Assert.hasText(id, "User ID cannot be empty");
        
        Optional<User> withRoles = userRepository.findByIdWithRolesAndPermissions(id);
        if (withRoles.isPresent()) {
            return withRoles;
        }
        return userRepository.findById(id);
    }

    @Override
    public UserDetailResponse getUserDetailById(String id) {
        User user = findById(id)
            .orElseThrow(() -> new BusinessException(
                "User not found with ID: " + id,
                UserErrorCode.USER_NOT_FOUND.name(),
                HttpStatus.NOT_FOUND
            ));
        return buildDetail(user);
    }

    public UserDetailResponse buildDetail(User user) {
        Assert.notNull(user, "User cannot be null");
        List<UserDetailResponse.AssignedRoleItem> roles = user.getUserRoles().stream()
            .filter(ur -> ur.isActive() && ur.getRole().isActive())
            .map(ur -> UserDetailResponse.AssignedRoleItem.builder()
                .id(ur.getRole().getId())
                .roleName(ur.getRole().getRoleName())
                .roleDescription(ur.getRole().getRoleDescription())
                .systemRole(ur.getRole().isSystemRole())
                .active(ur.getRole().isActive())
                .build())
            .collect(Collectors.toList());

        UserAccountStatus status;
        if (Boolean.FALSE.equals(user.getIsActive()) && user.getUsername() != null && user.getUsername().endsWith("_DELETED")) {
            status = UserAccountStatus.DELETED;
        } else if (Boolean.FALSE.equals(user.getIsActive())) {
            status = UserAccountStatus.DEACTIVATED;
        } else if (Boolean.TRUE.equals(user.getIsLocked())) {
            status = UserAccountStatus.LOCKED;
        } else {
            status = UserAccountStatus.ACTIVE;
        }

        return UserDetailResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .fullName(user.getFullName())
            .email(user.getEmail())
            .department(user.getDepartment())
            .employeeId(user.getEmployeeId())
            .ldapDn(user.getLdapDn())
            .active(user.getIsActive())
            .locked(user.getIsLocked())
            .createdAt(user.getCreatedAt())
            .createdBy(user.getCreatedBy())
            .updatedAt(user.getUpdatedAt())
            .updatedBy(user.getUpdatedBy())
            .lastLoginAt(user.getLastLoginAt())
            .lastActivity(user.getLastActivity())
            .status(status)
            .supervisor(buildUserRef(user.getSupervisorUserId()))
            .alternate(buildUserRef(user.getAlternateSupervisorUserId()))
            .roles(roles)
            .build();
    }

    private UserRefDto buildUserRef(String refUserId) {
        if (refUserId == null || refUserId.isBlank()) {
            return null;
        }
        return userRepository.findById(refUserId)
            .map(u -> UserRefDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .build())
            .orElse(null);
    }

    private UserListItemResponse toListItem(User user) {
        List<String> roleNames = user.getUserRoles().stream()
            .filter(ur -> ur.isActive() && ur.getRole().isActive())
            .map(ur -> ur.getRole().getRoleName())
            .distinct()
            .collect(Collectors.toList());
        UserAccountStatus status;
        if (Boolean.FALSE.equals(user.getIsActive()) && user.getUsername() != null && user.getUsername().endsWith("_DELETED")) {
            status = UserAccountStatus.DELETED;
        } else if (Boolean.FALSE.equals(user.getIsActive())) {
            status = UserAccountStatus.DEACTIVATED;
        } else if (Boolean.TRUE.equals(user.getIsLocked())) {
            status = UserAccountStatus.LOCKED;
        } else {
            status = UserAccountStatus.ACTIVE;
        }
        return UserListItemResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .fullName(user.getFullName())
            .email(user.getEmail())
            .roles(roleNames)
            .lastLoginAt(user.getLastLoginAt())
            .status(status)
            .build();
    }
    
    @Override
    public UserDetailResponse activate(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Activating user with ID: {}", user.getId());
        if (user.getUsername() != null && user.getUsername().endsWith("_DELETED")) {
            throw new BusinessException("Deleted user cannot be activated", UserErrorCode.USER_DELETED.name(), HttpStatus.BAD_REQUEST);
        }

        user.setIsActive(true);
        user.setIsLocked(false);
        user.setFailedAttempts(0);
        
        User saved = userRepository.save(user);
        log.info("User activated successfully with ID: {}", saved.getId());
        return buildDetail(saved);
    }
    
    @Override
    public UserDetailResponse deactivate(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Deactivating user with ID: {}", user.getId());
        
        user.setIsActive(false);
        
        // Invalidate all user sessions when deactivating
        invalidateAllUserSessions(user);
        
        User saved = userRepository.save(user);
        log.info("User deactivated successfully with ID: {}", saved.getId());
        return buildDetail(saved);
    }
    
    @Override
    public UserDetailResponse unlock(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Unlocking user with ID: {}", user.getId());
        
        user.setIsLocked(false);
        user.setFailedAttempts(0);
        
        User saved = userRepository.save(user);
        log.info("User unlocked successfully with ID: {}", saved.getId());
        return buildDetail(saved);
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

    private User createInternal(NewUserSpec spec) {
        log.info("Creating new user with username: {}", spec.username);
        if (userRepository.existsByUsername(spec.username)) {
            log.warn("Username already exists: {}", spec.username);
            throw new BusinessException("Username already exists: " + spec.username, UserErrorCode.USERNAME_CONFLICT.name(), HttpStatus.CONFLICT);
        }

        if (ldapService.searchUserByUsername(spec.username).isEmpty()) {
            log.warn("Username does not exist in LDAP: {}", spec.username);
            throw new BusinessException("Username does not exist in LDAP: " + spec.username, UserErrorCode.USERNAME_NOT_IN_LDAP.name(), HttpStatus.UNPROCESSABLE_ENTITY);
        }

        User user = new User();
        user.setUsername(spec.username);
        user.setEmail(spec.email);
        user.setFullName(spec.fullName);
        user.setDepartment(spec.department);
        user.setEmployeeId(spec.employeeId);
        user.setLdapDn(spec.ldapDn);
        user.setIsActive(spec.isActive != null ? spec.isActive : Boolean.TRUE);
        user.setIsLocked(Boolean.FALSE);
        user.setFailedAttempts(0);
        user.setSupervisorUserId(spec.supervisorUserId);
        user.setAlternateSupervisorUserId(spec.alternateSupervisorUserId);

        User createdUser = userRepository.save(user);
        if (spec.roleId != null && !spec.roleId.isBlank()) {
            rbacService.assignRole(createdUser.getId(), spec.roleId);
        }
        log.info("User created successfully with ID: {}", createdUser.getId());
        // Send welcome email (best-effort)
        try {
            if (createdUser.getEmail() != null && !createdUser.getEmail().isBlank()) {
                java.util.Map<String, Object> data = new java.util.HashMap<>();
                data.put("title", "Selamat Datang di BIOMEDILAB");
                data.put("heading", "Selamat Datang di BIOMEDILAB");
                data.put("fullName", createdUser.getFullName() != null ? createdUser.getFullName() : createdUser.getUsername());
                data.put("username", createdUser.getUsername());
                emailClient.sendEmail(createdUser.getEmail(), "Your BIOMEDILAB account is ready", "user-created", data);
            }
        } catch (Exception ignore) { }
        return createdUser;
    }

    private static final class NewUserSpec {
        private String username;
        private String email;
        private String fullName;
        private String department;
        private String employeeId;
        private String ldapDn;
        private Boolean isActive;
        private String supervisorUserId;
        private String alternateSupervisorUserId;
        private String roleId;

        private static NewUserSpec fromRequest(CreateUserRequest request) {
            NewUserSpec s = new NewUserSpec();
            s.username = request.getUsername();
            s.email = request.getEmail();
            s.fullName = request.getFullName();
            s.department = request.getDepartment();
            s.employeeId = request.getEmployeeId();
            s.ldapDn = request.getLdapDn();
            s.isActive = request.getIsActive();
            s.supervisorUserId = request.getSupervisorUserId();
            s.alternateSupervisorUserId = request.getAlternateSupervisorUserId();
            s.roleId = request.getRoleId();
            return s;
        }

        private static NewUserSpec fromEntity(User entity) {
            NewUserSpec s = new NewUserSpec();
            s.username = entity.getUsername();
            s.email = entity.getEmail();
            s.fullName = entity.getFullName();
            s.department = entity.getDepartment();
            s.employeeId = entity.getEmployeeId();
            s.ldapDn = entity.getLdapDn();
            s.isActive = entity.getIsActive();
            s.supervisorUserId = entity.getSupervisorUserId();
            s.alternateSupervisorUserId = entity.getAlternateSupervisorUserId();
            return s;
        }
    }
} 
