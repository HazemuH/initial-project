package com.biomedilab.gateway.rbac.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Projection DTO for listing users under a role with minimal columns
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleUserSummaryDto {

    private String userId;
    private String fullName;
    private String username;
    private String email;
    private String phoneNumber;
    private LocalDateTime startedRoleDate; // assignedAt
    private String latestStatus;           // derived from isActive/isLocked
}


