package com.biomedilab.gateway.auth.dto;

import com.biomedilab.gateway.auth.entity.Permission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for creating and updating permissions
 */
@Data
public class PermissionRequest {
    
    @NotBlank(message = "Permission name is required")
    @Size(min = 3, max = 128, message = "Permission name must be between 3 and 128 characters")
    private String permissionName;
    
    @Size(max = 1000, message = "Permission description cannot exceed 1000 characters")
    private String permissionDescription;
    
    @NotNull(message = "Resource type is required")
    private Permission.ResourceType resourceType;
    
    @Size(max = 512, message = "Resource path cannot exceed 512 characters")
    private String resourcePath;
    
    private Permission.HttpMethod httpMethod;
    
    @NotNull(message = "Action is required")
    private Permission.Action action;
    
    private Boolean isActive = true;
} 