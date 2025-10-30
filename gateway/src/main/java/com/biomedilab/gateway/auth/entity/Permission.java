package com.biomedilab.gateway.auth.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.UuidGenerator;

import java.util.HashSet;
import java.util.Set;

/**
 * Permission entity for RBAC (Role-Based Access Control)
 * Defines granular permissions for resources and actions
 */
@Entity
@Table(name = "permissions")
@Getter
@Setter
@ToString(callSuper = true)
public class Permission extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    public static final String CLASS_NAME = "Permission";
    
    public enum ResourceType {
        MENU, API, FUNCTION
    }
    
    public enum Action {
        VIEW,
        CREATE,
        UPDATE,
        DELETE,
        APPROVE,
        REJECT,
        REVIEW,
        DEACTIVATE,
        ACTIVATE,
        UNLOCK,
        EXPORT,
        MANAGE,
        ASSIGN
    }
    
    public enum HttpMethod {
        GET, POST, PUT, DELETE, PATCH, OPTIONS, HEAD
    }
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @NotBlank(message = "Permission name is required")
    @Size(min = 3, max = 128, message = "Permission name must be between 3 and 128 characters")
    @Column(name = "permission_name", length = 128, unique = true, nullable = false)
    private String permissionName;
    
    @Size(max = 1000, message = "Permission description cannot exceed 1000 characters")
    @Column(name = "permission_description", columnDefinition = "TEXT")
    private String permissionDescription;
    
    @NotNull(message = "Resource type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", length = 64, nullable = false)
    private ResourceType resourceType;
    
    @Size(max = 512, message = "Resource path cannot exceed 512 characters")
    @Column(name = "resource_path", length = 512)
    private String resourcePath;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "http_method", length = 16)
    private HttpMethod httpMethod;
    
    @NotNull(message = "Action is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "action", length = 64, nullable = false)
    private Action action;
    
    @Column(name = "is_active", nullable = false)
    private Boolean active = true;
    
    // Relationships
    @OneToMany(mappedBy = "permission")
    @ToString.Exclude
    private Set<RolePermission> rolePermissions = new HashSet<>();
    
    @OneToMany(mappedBy = "permission")
    @ToString.Exclude
    private Set<MenuPermission> menuPermissions = new HashSet<>();
    
    /**
     * Check if this permission is active
     * 
     * @return true if this permission is active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }
    
    /**
     * Check if this permission is for API access
     * 
     * @return true if this permission is for API access
     */
    public boolean isApiPermission() {
        return ResourceType.API.equals(resourceType);
    }
    
    /**
     * Check if this permission is for menu access
     * 
     * @return true if this permission is for menu access
     */
    public boolean isMenuPermission() {
        return ResourceType.MENU.equals(resourceType);
    }
    
    /**
     * Check if this permission is for function access
     * 
     * @return true if this permission is for function access
     */
    public boolean isFunctionPermission() {
        return ResourceType.FUNCTION.equals(resourceType);
    }
    
    /**
     * Get the number of roles that have this permission
     * 
     * @return number of roles
     */
    public int getRoleCount() {
        return rolePermissions != null ? rolePermissions.size() : 0;
    }
    
    /**
     * Get the number of menus that require this permission
     * 
     * @return number of menus
     */
    public int getMenuCount() {
        return menuPermissions != null ? menuPermissions.size() : 0;
    }
    
    /**
     * Check if this permission matches a specific API request
     * 
     * @param path API path
     * @param method HTTP method
     * @return true if permission matches
     */
    public boolean matchesApiRequest(String path, String method) {
        if (!isApiPermission()) {
            return false;
        }
        
        // Check HTTP method
        if (httpMethod != null && !httpMethod.name().equalsIgnoreCase(method)) {
            return false;
        }
        
        // Check resource path (supports Ant-style patterns)
        if (resourcePath != null && !matchesPathPattern(resourcePath, path)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Check if path matches Ant-style pattern
     * 
     * @param pattern Ant-style pattern
     * @param path path to check
     * @return true if path matches pattern
     */
    private boolean matchesPathPattern(String pattern, String path) {
        if (pattern == null || path == null) {
            return false;
        }
        
        // Simple pattern matching - can be enhanced with AntPathMatcher
        if (pattern.equals(path)) {
            return true;
        }
        
        // Handle wildcard patterns
        if (pattern.endsWith("/**")) {
            String basePattern = pattern.substring(0, pattern.length() - 2);
            return path.startsWith(basePattern);
        }
        
        if (pattern.endsWith("/*")) {
            String basePattern = pattern.substring(0, pattern.length() - 1);
            return path.startsWith(basePattern) && path.substring(basePattern.length()).contains("/");
        }
        
        return false;
    }
    
    /**
     * Get a human-readable description of the permission
     * 
     * @return formatted description
     */
    public String getFormattedDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(action.name());
        
        if (resourceType != null) {
            sb.append(" ").append(resourceType.name().toLowerCase());
        }
        
        if (resourcePath != null) {
            sb.append(" at ").append(resourcePath);
        }
        
        if (httpMethod != null) {
            sb.append(" via ").append(httpMethod.name());
        }
        
        return sb.toString();
    }
    
    /**
     * Get permission name
     * 
     * @return the permission name
     */
    public String getPermissionName() {
        return this.permissionName;
    }
} 