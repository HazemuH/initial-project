package com.bmi.bot.gateway.auth.service;

import com.bmi.bot.gateway.auth.entity.Permission;
import com.bmi.bot.gateway.auth.entity.Role;
import com.bmi.bot.gateway.auth.entity.User;

import java.util.List;
import java.util.Set;

/**
 * RBAC Service for dynamic permission checking and role management
 * Provides enterprise-grade access control with path and HTTP method granularity
 */
public interface RbacService {
    
    /**
     * Check if a user has a specific permission
     * 
     * @param user user entity
     * @param permissionName permission name to check
     * @return true if user has the permission
     */
    boolean hasPermission(User user, String permissionName);
    
    /**
     * Check if a user has permission for a specific API request
     * 
     * @param user user entity
     * @param path API path
     * @param method HTTP method
     * @param action required action
     * @return true if user has permission for the request
     */
    boolean hasApiPermission(User user, String path, String method, String action);
    
    /**
     * Check if a user has permission for a specific menu
     * 
     * @param user user entity
     * @param menuPath menu path
     * @return true if user has permission for the menu
     */
    boolean hasMenuPermission(User user, String menuPath);
    
    /**
     * Check if a user has a specific role
     * 
     * @param user user entity
     * @param roleName role name to check
     * @return true if user has the role
     */
    boolean hasRole(User user, String roleName);
    
    /**
     * Check if a user has any of the specified roles
     * 
     * @param user user entity
     * @param roleNames array of role names to check
     * @return true if user has any of the roles
     */
    boolean hasAnyRole(User user, String... roleNames);
    
    /**
     * Check if a user has all of the specified roles
     * 
     * @param user user entity
     * @param roleNames array of role names to check
     * @return true if user has all of the roles
     */
    boolean hasAllRoles(User user, String... roleNames);
    
    /**
     * Get all active roles for a user
     * 
     * @param user user entity
     * @return set of active roles
     */
    Set<Role> getUserRoles(User user);
    
    /**
     * Get all permissions for a user (from all their roles)
     * 
     * @param user user entity
     * @return set of permissions
     */
    Set<Permission> getUserPermissions(User user);
    
    /**
     * Get all API permissions for a user
     * 
     * @param user user entity
     * @return set of API permissions
     */
    Set<Permission> getUserApiPermissions(User user);
    
    /**
     * Get all menu permissions for a user
     * 
     * @param user user entity
     * @return set of menu permissions
     */
    Set<Permission> getUserMenuPermissions(User user);
    
    /**
     * Get all function permissions for a user
     * 
     * @param user user entity
     * @return set of function permissions
     */
    Set<Permission> getUserFunctionPermissions(User user);
    
    /**
     * Check if a user can perform a specific action on a resource
     * 
     * @param user user entity
     * @param resourceType resource type (API, MENU, FUNCTION)
     * @param resourcePath resource path
     * @param httpMethod HTTP method (can be null for non-API resources)
     * @param action required action
     * @return true if user can perform the action
     */
    boolean canPerformAction(User user, String resourceType, String resourcePath, String httpMethod, String action);
    
    /**
     * Get all users with a specific role
     * 
     * @param roleName role name
     * @return list of users with the role
     */
    List<User> getUsersWithRole(String roleName);
    
    /**
     * Get all users with a specific permission
     * 
     * @param permissionName permission name
     * @return list of users with the permission
     */
    List<User> getUsersWithPermission(String permissionName);
    
    /**
     * Check if a user's permissions have changed and need refresh
     * 
     * @param user user entity
     * @return true if permissions need refresh
     */
    boolean needsPermissionRefresh(User user);
    
    /**
     * Refresh user permissions (clear cache, reload from database)
     * 
     * @param user user entity
     */
    void refreshUserPermissions(User user);
    
    /**
     * Get permission summary for a user (for debugging/audit)
     * 
     * @param user user entity
     * @return formatted permission summary
     */
    String getUserPermissionSummary(User user);
} 