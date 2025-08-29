package com.bmi.bot.gateway.rbac.dto;

import lombok.Data;

@Data
public class RoleDto {
	private String id;
	private String roleName;
	private String roleDescription;
	private Boolean active;
	private Boolean systemRole;
	private Long permissionCount;
} 