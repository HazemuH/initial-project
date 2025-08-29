package com.bmi.bot.gateway.auth.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for role responses
 */
@Data
public class RoleResponse {
    
    private String id;
    private String roleName;
    private String roleDescription;
    private Boolean systemRole;
    private Boolean active;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private int userCount;
    private int permissionCount;
    private List<String> permissions;
    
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
} 