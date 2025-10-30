package com.biomedilab.gateway.auth.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

/**
 * Menu Permission Entity
 * Links menus to required permissions for access control
 */
@Entity
@Table(name = "menu_permissions", indexes = {
    @Index(name = "idx_menu_permission_menu_id", columnList = "menu_id"),
    @Index(name = "idx_menu_permission_permission_id", columnList = "permission_id"),
    @Index(name = "idx_menu_permission_unique", columnList = "menu_id,permission_id", unique = true)
})
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class MenuPermission extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id", nullable = false, foreignKey = @ForeignKey(name = "fk_menu_permission_menu"))
    private Menu menu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "permission_id", nullable = false)
    private Permission permission;
    
    /**
     * Get permission
     * 
     * @return the permission
     */
    public Permission getPermission() {
        return this.permission;
    }

    @Column(name = "is_required", nullable = false)
    private Boolean required = true;

    @Column(name = "access_level", length = 50)
    @Enumerated(EnumType.STRING)
    private AccessLevel accessLevel = AccessLevel.VIEW;

    @Column(name = "description", length = 500)
    private String description;

    /**
     * Access levels for menu permissions
     */
    public enum AccessLevel {
        VIEW,           // Can view the menu
        CREATE,         // Can create items through the menu
        UPDATE,         // Can update items through the menu
        DELETE,         // Can delete items through the menu
        APPROVE,        // Can approve items through the menu
        ADMIN           // Full administrative access through the menu
    }

    /**
     * Get menu name for display purposes
     */
    public String getMenuName() {
        return menu != null ? menu.getMenuName() : null;
    }

    /**
     * Get permission name for display purposes
     */
    public String getPermissionName() {
        return permission != null ? permission.getPermissionName() : null;
    }

    /**
     * Check if this permission is required for menu access
     */
    public boolean isRequired() {
        return Boolean.TRUE.equals(required);
    }

    /**
     * Check if this menu permission grants the specified access level
     */
    public boolean grantsAccess(AccessLevel requiredLevel) {
        if (accessLevel == null || requiredLevel == null) {
            return false;
        }
        
        // Define hierarchy of access levels
        switch (requiredLevel) {
            case VIEW:
                return true; // All access levels include view
            case CREATE:
                return accessLevel == AccessLevel.CREATE || 
                       accessLevel == AccessLevel.UPDATE || 
                       accessLevel == AccessLevel.DELETE || 
                       accessLevel == AccessLevel.APPROVE || 
                       accessLevel == AccessLevel.ADMIN;
            case UPDATE:
                return accessLevel == AccessLevel.UPDATE || 
                       accessLevel == AccessLevel.DELETE || 
                       accessLevel == AccessLevel.APPROVE || 
                       accessLevel == AccessLevel.ADMIN;
            case DELETE:
                return accessLevel == AccessLevel.DELETE || 
                       accessLevel == AccessLevel.ADMIN;
            case APPROVE:
                return accessLevel == AccessLevel.APPROVE || 
                       accessLevel == AccessLevel.ADMIN;
            case ADMIN:
                return accessLevel == AccessLevel.ADMIN;
            default:
                return false;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MenuPermission that = (MenuPermission) o;
        return Objects.equals(menu != null ? menu.getId() : null, that.menu != null ? that.menu.getId() : null) &&
               Objects.equals(permission != null ? permission.getId() : null, that.permission != null ? that.permission.getId() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), 
                          menu != null ? menu.getId() : null, 
                          permission != null ? permission.getId() : null);
    }
} 