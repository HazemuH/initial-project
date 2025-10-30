package com.biomedilab.gateway.auth.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

/**
 * RolePermission entity for many-to-many relationship between roles and permissions
 * Tracks permission grants with additional metadata
 */
@Entity
@Table(name = "role_permissions")
@Getter
@Setter
@ToString(callSuper = true)
public class RolePermission extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    public static final String CLASS_NAME = "RolePermission";
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
    
    @ManyToOne
    @JoinColumn(name = "permission_id", nullable = false)
    private Permission permission;
    
    @Column(name = "granted_at", nullable = false)
    private LocalDateTime grantedAt;
    
    @Column(name = "granted_by", length = 128)
    private String grantedBy;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    /**
     * Check if this role permission is active
     * 
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }
    
    /**
     * Get the role name from the associated role
     * 
     * @return role name or null if role is not set
     */
    public String getRoleName() {
        return role != null ? role.getRoleName() : null;
    }
    
    /**
     * Get the permission name from the associated permission
     * 
     * @return permission name or null if permission is not set
     */
    public String getPermissionName() {
        return permission != null ? permission.getPermissionName() : null;
    }
    
    /**
     * Get the role ID
     * 
     * @return role ID or null if role is not set
     */
    public String getRoleId() {
        return role != null ? role.getId() : null;
    }
    
    /**
     * Get the permission ID
     * 
     * @return permission ID or null if permission is not set
     */
    public String getPermissionId() {
        return permission != null ? permission.getId() : null;
    }
} 