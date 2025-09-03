package com.bmi.bot.gateway.rbac.dto;

import com.bmi.bot.gateway.auth.entity.Permission;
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
public class PermissionSummaryDto {

    private String id;
    private String permissionName;
    private String permissionDescription;
    private Permission.ResourceType resourceType;
    private Permission.HttpMethod httpMethod;
    private String resourcePath;
    private Permission.Action action;
    private boolean active;
    private long roleCount;
}


