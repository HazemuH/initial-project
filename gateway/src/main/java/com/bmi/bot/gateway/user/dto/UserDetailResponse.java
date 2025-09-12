package com.bmi.bot.gateway.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailResponse {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private String department;
    private String employeeId;
    private String ldapDn;
    private Boolean active;
    private Boolean locked;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private LocalDateTime lastLoginAt;
    private LocalDateTime lastActivity;
    private UserAccountStatus status;
    private String supervisorUserId;
    private String alternateSupervisorUserId;

    private List<AssignedRoleItem> roles;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignedRoleItem {
        private String id;
        private String roleName;
        private String roleDescription;
        private Boolean systemRole;
        private Boolean active;
    }
}


