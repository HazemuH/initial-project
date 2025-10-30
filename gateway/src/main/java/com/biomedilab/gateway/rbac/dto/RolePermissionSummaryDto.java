package com.biomedilab.gateway.rbac.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionSummaryDto {

    private String id;
    private String roleId;
    private String roleName;
    private String permissionId;
    private String permissionName;
    private boolean active;
}

