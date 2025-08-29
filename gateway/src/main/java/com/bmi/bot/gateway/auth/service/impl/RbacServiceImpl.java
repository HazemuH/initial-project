package com.bmi.bot.gateway.auth.service.impl;

import com.bmi.bot.gateway.auth.entity.Permission;
import com.bmi.bot.gateway.auth.entity.Role;
import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.entity.UserRole;
import com.bmi.bot.gateway.auth.repository.PermissionRepository;
import com.bmi.bot.gateway.auth.repository.RoleRepository;
import com.bmi.bot.gateway.auth.repository.UserRoleRepository;
import com.bmi.bot.gateway.auth.repository.UserRepository;
import com.bmi.bot.gateway.auth.service.RbacService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * RBAC Service implementation with caching and performance optimization
 * Provides enterprise-grade access control with path and HTTP method granularity
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RbacServiceImpl implements RbacService {

    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;

    @Override
    @Cacheable(value = "userPermissions", key = "#user.id")
    public boolean hasPermission(User user, String permissionName) {
        Assert.notNull(user, "User cannot be null");
        Assert.hasText(permissionName, "Permission name cannot be empty");
        
        log.debug("Checking permission '{}' for user: {}", permissionName, user.getUsername());
        
        Set<Permission> userPermissions = getUserPermissions(user);
        boolean hasPermission = userPermissions.stream()
            .anyMatch(permission -> permissionName.equals(permission.getPermissionName()) && permission.isActive());
        
        log.debug("User {} {} permission '{}'", user.getUsername(), hasPermission ? "has" : "does not have", permissionName);
        return hasPermission;
    }

    @Override
    @Cacheable(value = "userApiPermissions", key = "#user.id + '_' + #path + '_' + #method + '_' + #action")
    public boolean hasApiPermission(User user, String path, String method, String action) {
        Assert.notNull(user, "User cannot be null");
        Assert.hasText(path, "Path cannot be empty");
        Assert.hasText(method, "HTTP method cannot be empty");
        Assert.hasText(action, "Action cannot be empty");
        
        log.debug("Checking API permission for user: {} - Path: {} - Method: {} - Action: {}", 
            user.getUsername(), path, method, action);
        
        Set<Permission> apiPermissions = getUserApiPermissions(user);
        boolean hasPermission = apiPermissions.stream()
            .anyMatch(permission -> permission.matchesApiRequest(path, method) && 
                action.equals(permission.getAction().name()) && permission.isActive());
        
        log.debug("User {} {} API permission for {} {} {}", 
            user.getUsername(), hasPermission ? "has" : "does not have", method, path, action);
        return hasPermission;
    }

    @Override
    @Cacheable(value = "userMenuPermissions", key = "#user.id + '_' + #menuPath")
    public boolean hasMenuPermission(User user, String menuPath) {
        Assert.notNull(user, "User cannot be null");
        Assert.hasText(menuPath, "Menu path cannot be empty");
        
        log.debug("Checking menu permission for user: {} - Menu: {}", user.getUsername(), menuPath);
        
        Set<Permission> menuPermissions = getUserMenuPermissions(user);
        boolean hasPermission = menuPermissions.stream()
            .anyMatch(permission -> menuPath.equals(permission.getResourcePath()) && 
                Permission.Action.VIEW.equals(permission.getAction()) && permission.isActive());
        
        log.debug("User {} {} menu permission for {}", 
            user.getUsername(), hasPermission ? "has" : "does not have", menuPath);
        return hasPermission;
    }

    @Override
    @Cacheable(value = "userRoles", key = "#user.id")
    public boolean hasRole(User user, String roleName) {
        Assert.notNull(user, "User cannot be null");
        Assert.hasText(roleName, "Role name cannot be empty");
        
        log.debug("Checking role '{}' for user: {}", roleName, user.getUsername());
        
        Set<Role> userRoles = getUserRoles(user);
        boolean hasRole = userRoles.stream()
            .anyMatch(role -> roleName.equals(role.getRoleName()) && role.isActive());
        
        log.debug("User {} {} role '{}'", user.getUsername(), hasRole ? "has" : "does not have", roleName);
        return hasRole;
    }

    @Override
    @Cacheable(value = "userAnyRoles", key = "#user.id + '_' + #roleNames.hashCode()")
    public boolean hasAnyRole(User user, String... roleNames) {
        Assert.notNull(user, "User cannot be null");
        Assert.notEmpty(roleNames, "Role names cannot be empty");
        
        log.debug("Checking if user {} has any of roles: {}", user.getUsername(), String.join(", ", roleNames));
        
        Set<Role> userRoles = getUserRoles(user);
        boolean hasAnyRole = userRoles.stream()
            .anyMatch(role -> role.isActive() && 
                java.util.Arrays.stream(roleNames).anyMatch(roleName -> roleName.equals(role.getRoleName())));
        
        log.debug("User {} {} any of the specified roles", 
            user.getUsername(), hasAnyRole ? "has" : "does not have");
        return hasAnyRole;
    }

    @Override
    @Cacheable(value = "userAllRoles", key = "#user.id + '_' + #roleNames.hashCode()")
    public boolean hasAllRoles(User user, String... roleNames) {
        Assert.notNull(user, "User cannot be null");
        Assert.notEmpty(roleNames, "Role names cannot be empty");
        
        log.debug("Checking if user {} has all roles: {}", user.getUsername(), String.join(", ", roleNames));
        
        Set<Role> userRoles = getUserRoles(user);
        Set<String> userRoleNames = userRoles.stream()
            .filter(Role::isActive)
            .map(Role::getRoleName)
            .collect(Collectors.toSet());
        
        boolean hasAllRoles = java.util.Arrays.stream(roleNames)
            .allMatch(userRoleNames::contains);
        
        log.debug("User {} {} all of the specified roles", 
            user.getUsername(), hasAllRoles ? "has" : "does not have");
        return hasAllRoles;
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Role> getUserRoles(User user) {
        log.debug("Getting roles for user: {}", user.getUsername());
        
        List<UserRole> userRoles = userRoleRepository.findByUserAndActiveTrue(user);
        Set<Role> roles = userRoles.stream()
            .filter(UserRole::isValid)
            .map(UserRole::getRole)
            .filter(Role::isActive)
            .collect(Collectors.toSet());
        
        log.debug("User {} has {} active roles", user.getUsername(), roles.size());
        return roles;
    }

    @Override
    @Cacheable(value = "userPermissions", key = "#user.id")
    public Set<Permission> getUserPermissions(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.debug("Getting all permissions for user: {}", user.getUsername());
        
        Set<Role> userRoles = getUserRoles(user);
        Set<Permission> permissions = new HashSet<>();
        
        for (Role role : userRoles) {
            Set<Permission> rolePermissions = role.getRolePermissions().stream()
                .map(rolePermission -> rolePermission.getPermission())
                .filter(Permission::isActive)
                .collect(Collectors.toSet());
            permissions.addAll(rolePermissions);
        }
        
        log.debug("User {} has {} total permissions", user.getUsername(), permissions.size());
        return permissions;
    }

    @Override
    @Cacheable(value = "userApiPermissions", key = "#user.id")
    public Set<Permission> getUserApiPermissions(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.debug("Getting API permissions for user: {}", user.getUsername());
        
        Set<Permission> allPermissions = getUserPermissions(user);
        Set<Permission> apiPermissions = allPermissions.stream()
            .filter(Permission::isApiPermission)
            .collect(Collectors.toSet());
        
        log.debug("User {} has {} API permissions", user.getUsername(), apiPermissions.size());
        return apiPermissions;
    }

    @Override
    @Cacheable(value = "userMenuPermissions", key = "#user.id")
    public Set<Permission> getUserMenuPermissions(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.debug("Getting menu permissions for user: {}", user.getUsername());
        
        Set<Permission> allPermissions = getUserPermissions(user);
        Set<Permission> menuPermissions = allPermissions.stream()
            .filter(Permission::isMenuPermission)
            .collect(Collectors.toSet());
        
        log.debug("User {} has {} menu permissions", user.getUsername(), menuPermissions.size());
        return menuPermissions;
    }

    @Override
    @Cacheable(value = "userFunctionPermissions", key = "#user.id")
    public Set<Permission> getUserFunctionPermissions(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.debug("Getting function permissions for user: {}", user.getUsername());
        
        Set<Permission> allPermissions = getUserPermissions(user);
        Set<Permission> functionPermissions = allPermissions.stream()
            .filter(Permission::isFunctionPermission)
            .collect(Collectors.toSet());
        
        log.debug("User {} has {} function permissions", user.getUsername(), functionPermissions.size());
        return functionPermissions;
    }

    @Override
    @Cacheable(value = "userActionPermissions", key = "#user.id + '_' + #resourceType + '_' + #resourcePath + '_' + #httpMethod + '_' + #action")
    public boolean canPerformAction(User user, String resourceType, String resourcePath, String httpMethod, String action) {
        Assert.notNull(user, "User cannot be null");
        Assert.hasText(resourceType, "Resource type cannot be empty");
        Assert.hasText(action, "Action cannot be empty");
        
        log.debug("Checking if user {} can perform action '{}' on resource type '{}' at path '{}' via method '{}'", 
            user.getUsername(), action, resourceType, resourcePath, httpMethod);
        
        Set<Permission> userPermissions = getUserPermissions(user);
        boolean canPerform = userPermissions.stream()
            .anyMatch(permission -> 
                resourceType.equals(permission.getResourceType().name()) &&
                (resourcePath == null || resourcePath.equals(permission.getResourcePath())) &&
                (httpMethod == null || httpMethod.equals(permission.getHttpMethod().name())) &&
                action.equals(permission.getAction().name()) &&
                permission.isActive());
        
        log.debug("User {} {} perform action '{}' on resource type '{}'", 
            user.getUsername(), canPerform ? "can" : "cannot", action, resourceType);
        return canPerform;
    }

    @Override
    @Cacheable(value = "usersWithRole", key = "#roleName")
    public List<User> getUsersWithRole(String roleName) {
        log.debug("Getting users with role: {}", roleName);
        
        List<User> users = userRepository.findDistinctByUserRoles_Role_RoleNameAndUserRoles_ActiveTrueAndIsActiveTrue(roleName);
        
        log.debug("Found {} users with role {}", users.size(), roleName);
        return users;
    }

    @Override
    @Cacheable(value = "usersWithPermission", key = "#permissionName")
    public List<User> getUsersWithPermission(String permissionName) {
        Assert.hasText(permissionName, "Permission name cannot be empty");
        
        log.debug("Getting users with permission: {}", permissionName);
        
        // This is a more complex query that might need optimization
        // For now, we'll get all users and filter by permission
        // In production, consider using a dedicated query or view
        
        List<User> allUsers = userRoleRepository.findAll().stream()
            .filter(UserRole::isValid)
            .map(UserRole::getUser)
            .filter(User::getIsActive)
            .distinct()
            .collect(Collectors.toList());
        
        List<User> usersWithPermission = allUsers.stream()
            .filter(user -> hasPermission(user, permissionName))
            .collect(Collectors.toList());
        
        log.debug("Found {} users with permission: {}", usersWithPermission.size(), permissionName);
        return usersWithPermission;
    }

    @Override
    public boolean needsPermissionRefresh(User user) {
        Assert.notNull(user, "User cannot be null");
        
        // Check if user's last activity is older than cache TTL
        // This is a simple implementation - in production, consider more sophisticated cache invalidation
        LocalDateTime lastActivity = user.getLastActivity();
        if (lastActivity == null) {
            return true;
        }
        
        // Cache TTL: 15 minutes
        LocalDateTime cacheExpiry = lastActivity.plusMinutes(15);
        boolean needsRefresh = LocalDateTime.now().isAfter(cacheExpiry);
        
        if (needsRefresh) {
            log.debug("User {} needs permission refresh (last activity: {})", user.getUsername(), lastActivity);
        }
        
        return needsRefresh;
    }

    @Override
    @CacheEvict(value = {"userPermissions", "userApiPermissions", "userMenuPermissions", "userFunctionPermissions", "userRoles", "userAnyRoles", "userAllRoles", "userActionPermissions"}, key = "#user.id")
    public void refreshUserPermissions(User user) {
        Assert.notNull(user, "User cannot be null");
        
        log.info("Refreshing permissions for user: {}", user.getUsername());
        
        // Clear all caches for this user
        // The @CacheEvict annotations will handle this automatically
        
        log.info("Permissions refreshed for user: {}", user.getUsername());
    }

    @Override
    public String getUserPermissionSummary(User user) {
        Assert.notNull(user, "User cannot be null");
        
        Set<Role> roles = getUserRoles(user);
        Set<Permission> permissions = getUserPermissions(user);
        
        StringBuilder summary = new StringBuilder();
        summary.append("Permission Summary for User: ").append(user.getUsername()).append("\n");
        summary.append("=====================================\n");
        summary.append("Roles (").append(roles.size()).append("):\n");
        
        for (Role role : roles) {
            summary.append("  - ").append(role.getRoleName())
                .append(" (System: ").append(role.isSystemRole()).append(")\n");
        }
        
        summary.append("\nPermissions (").append(permissions.size()).append("):\n");
        
        // Group permissions by resource type
        permissions.stream()
            .collect(Collectors.groupingBy(Permission::getResourceType))
            .forEach((resourceType, perms) -> {
                summary.append("  ").append(resourceType).append(":\n");
                perms.forEach(perm -> 
                    summary.append("    - ").append(perm.getFormattedDescription()).append("\n"));
            });
        
        return summary.toString();
    }
} 