package com.biomedilab.gateway.auth.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.UuidGenerator;

import java.util.HashSet;
import java.util.Set;

/**
 * Role entity for RBAC (Role-Based Access Control)
 * Defines roles that can be assigned to users
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@ToString(callSuper = true)
public class Role extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    public static final String CLASS_NAME = "Role";
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @NotBlank(message = "Role name is required")
    @Size(min = 3, max = 128, message = "Role name must be between 3 and 128 characters")
    @Column(name = "role_name", length = 128, unique = true, nullable = false)
    private String roleName;
    
    @Size(max = 1000, message = "Role description cannot exceed 1000 characters")
    @Column(name = "role_description", columnDefinition = "TEXT")
    private String roleDescription;
    
    @Column(name = "is_system_role", nullable = false)
    private Boolean systemRole = false;
    
    @Column(name = "is_active", nullable = false)
    private Boolean active = true;
    
    // Relationships
    @OneToMany(mappedBy = "role")
    @ToString.Exclude
    private Set<UserRole> userRoles = new HashSet<>();
    
    @OneToMany(mappedBy = "role")
    @ToString.Exclude
    private Set<RolePermission> rolePermissions = new HashSet<>();
    
    /**
     * Check if this is a system role
     * 
     * @return true if this is a system role
     */
    public boolean isSystemRole() {
        return Boolean.TRUE.equals(systemRole);
    }
    
    /**
     * Check if this role is active
     * 
     * @return true if this role is active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }
    
    /**
     * Get the number of users assigned to this role
     * 
     * @return number of users
     */
    public int getUserCount() {
        return userRoles != null ? userRoles.size() : 0;
    }
    
    /**
     * Get the number of permissions assigned to this role
     * 
     * @return number of permissions
     */
    public int getPermissionCount() {
        return rolePermissions != null ? rolePermissions.size() : 0;
    }
    
    /**
     * Check if this role can be deleted
     * System roles cannot be deleted
     * 
     * @return true if role can be deleted
     */
    public boolean canBeDeleted() {
        return !isSystemRole();
    }
    
    /**
     * Check if this role can be deactivated
     * System roles cannot be deactivated
     * 
     * @return true if role can be deactivated
     */
    public boolean canBeDeactivated() {
        return !isSystemRole();
    }

    /**
     * Get role name
     * 
     * @return the role name
     */
    public String getRoleName() {
        return this.roleName;
    }
} 