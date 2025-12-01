package com.example.gateway.rbac.service;

import com.example.gateway.auth.entity.Permission;
import com.example.gateway.auth.entity.Role;
import com.example.gateway.auth.entity.User;
import com.example.gateway.rbac.dto.ModuleGroupDto;
import com.example.gateway.rbac.dto.PermissionSummaryDto;
import com.example.gateway.rbac.dto.RoleCreateRequest;
import com.example.gateway.rbac.dto.RoleDto;
import com.example.gateway.rbac.dto.RoleMatrixResponse;
import com.example.gateway.rbac.dto.RoleMatrixUpdateRequest;
import com.example.gateway.rbac.dto.RolePermissionSummaryDto;
import com.example.gateway.rbac.dto.RoleUpdateRequest;
import com.example.gateway.rbac.dto.RoleUserSummaryDto;
import com.example.gateway.rbac.dto.UserRoleSummaryDto;
import com.example.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Set;

public interface RbacService {

	List<RoleDto> getRoles();

	Page<RoleDto> getRoles(Criteria criteria, Pageable pageable);

	RoleDto getRoleById(String roleId);

	RoleDto updateRole(String roleId, RoleUpdateRequest request);

	void deleteRole(String roleId);

	List<PermissionSummaryDto> getPermissions();

	Page<PermissionSummaryDto> getPermissions(Criteria criteria, Pageable pageable);

	Page<RolePermissionSummaryDto> getRolePermissions(Criteria criteria, Pageable pageable);

	Page<UserRoleSummaryDto> getUserRoles(Criteria criteria, Pageable pageable);

	List<UserRoleSummaryDto> getUserRoles(String userId);

	void assignRole(String userId, String roleId);

	void removeRole(String userId, String roleId);

	RoleDto createRole(RoleCreateRequest request);

	boolean hasPermission(User user, String permissionName);

	boolean hasApiPermission(User user, String path, String method, String action);

	boolean hasMenuPermission(User user, String menuPath);

	boolean hasRole(User user, String roleName);

	boolean hasAnyRole(User user, String... roleNames);

	boolean hasAllRoles(User user, String... roleNames);

	Set<Role> getUserRoles(User user);

	Set<Permission> getUserPermissions(User user);

	Set<Permission> getUserApiPermissions(User user);

	Set<Permission> getUserMenuPermissions(User user);

	Set<Permission> getUserFunctionPermissions(User user);

	boolean canPerformAction(User user, String resourceType, String resourcePath, String httpMethod, String action);

	List<User> getUsersWithRole(String roleName);

	List<User> getUsersWithPermission(String permissionName);

	boolean needsPermissionRefresh(User user);

	void refreshUserPermissions(User user);

	/** Get role matrix for UI */
	RoleMatrixResponse getRoleMatrix(String roleId);

	/** Replace role matrix */
	int updateRoleMatrix(String roleId, RoleMatrixUpdateRequest request);

	/** Users in a role (summary columns for UI table) */
	org.springframework.data.domain.Page<RoleUserSummaryDto> getUsersInRole(String roleId, org.springframework.data.domain.Pageable pageable);

	/** Matrix master for FE (no role context) */
	java.util.List<ModuleGroupDto> getMatrixMaster();
}

