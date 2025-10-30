package com.biomedilab.gateway.auth.dto;

import com.biomedilab.gateway.rbac.dto.RoleMatrixUpdateRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for creating and updating roles
 */
@Data
public class RoleRequest {
    
    @NotBlank(message = "Role name is required")
    @Size(min = 3, max = 128, message = "Role name must be between 3 and 128 characters")
    private String roleName;
    
    @Size(max = 1000, message = "Role description cannot exceed 1000 characters")
    private String roleDescription;
    
    private Boolean isActive = true;

    // Optional: role permission matrix changes applied during update
    private RoleMatrixUpdateRequest matrix;
} 