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
 * UserRole entity for many-to-many relationship between users and roles
 * Tracks role assignments with additional metadata
 */
@Entity
@Table(name = "user_roles")
@Getter
@Setter
@ToString(callSuper = true)
public class UserRole extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    public static final String CLASS_NAME = "UserRole";
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
    
    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;
    
    @Column(name = "assigned_by", length = 128)
    private String assignedBy;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Column(name = "is_active", nullable = false)
    private Boolean active = true;
    
    /**
     * Check if this role assignment is active
     * 
     * @return true if role assignment is active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }
    
    /**
     * Check if this role assignment has expired
     * 
     * @return true if role assignment has expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * Check if this role assignment is valid (active and not expired)
     * 
     * @return true if role assignment is valid
     */
    public boolean isValid() {
        return isActive() && !isExpired();
    }
    
    /**
     * Get the username from the associated user
     * 
     * @return username or null if user is not set
     */
    public String getUsername() {
        return user != null ? user.getUsername() : null;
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
     * Get the user ID
     * 
     * @return user ID or null if user is not set
     */
    public String getUserId() {
        return user != null ? user.getId() : null;
    }
    
    /**
     * Get the role ID
     * 
     * @return role ID or null if role is not set
     */
    public String getRoleId() {
        return role != null ? role.getId() : null;
    }
} 