package com.biomedilab.gateway.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating existing users
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    @Size(min = 3, max = 128, message = "Username must be between 3 and 128 characters")
    private String username;
    
    @Email(message = "Email should be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;
    
    @Size(max = 255, message = "Full name must not exceed 255 characters")
    private String fullName;
    
    @Size(max = 128, message = "Department must not exceed 128 characters")
    private String department;
    
    @Size(max = 64, message = "Employee ID must not exceed 64 characters")
    private String employeeId;
    
    @Size(max = 512, message = "LDAP DN must not exceed 512 characters")
    private String ldapDn;
    
    private Boolean isActive;

    // Role and supervisor updates
    private String roleId;
    private String supervisorUserId;
    private String alternateSupervisorUserId;
} 