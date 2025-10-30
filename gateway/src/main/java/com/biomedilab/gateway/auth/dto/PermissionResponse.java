package com.biomedilab.gateway.auth.dto;

import com.biomedilab.gateway.auth.entity.Permission;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for permission responses
 */
@Data
public class PermissionResponse {
    
    private String id;
    private String permissionName;
    private String permissionDescription;
    private Permission.ResourceType resourceType;
    private String resourcePath;
    private Permission.HttpMethod httpMethod;
    private Permission.Action action;
    private Boolean active;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private int roleCount;
    private int menuCount;
    private String formattedDescription;
    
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
        return Permission.ResourceType.API.equals(resourceType);
    }
    
    /**
     * Check if this permission is for menu access
     * 
     * @return true if this permission is for menu access
     */
    public boolean isMenuPermission() {
        return Permission.ResourceType.MENU.equals(resourceType);
    }
    
    /**
     * Check if this permission is for function access
     * 
     * @return true if this permission is for function access
     */
    public boolean isFunctionPermission() {
        return Permission.ResourceType.FUNCTION.equals(resourceType);
    }
} 