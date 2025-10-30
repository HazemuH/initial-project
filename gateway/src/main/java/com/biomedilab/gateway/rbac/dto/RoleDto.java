package com.biomedilab.gateway.rbac.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleDto {
	private String id;
	private String roleName;
	private String roleDescription;
	private Boolean active;
	private Boolean systemRole;
	private Long permissionCount;
} 