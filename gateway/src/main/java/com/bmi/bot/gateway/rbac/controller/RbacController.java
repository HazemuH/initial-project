package com.bmi.bot.gateway.rbac.controller;

import com.bmi.bot.gateway.rbac.dto.AssignRoleRequest;
import com.bmi.bot.gateway.rbac.dto.PermissionSummaryDto;
import com.bmi.bot.gateway.rbac.dto.RoleCreateRequest;
import com.bmi.bot.gateway.rbac.dto.RoleDto;
import com.bmi.bot.gateway.rbac.dto.RolePermissionSummaryDto;
import com.bmi.bot.gateway.rbac.dto.RoleUpdateRequest;
import com.bmi.bot.gateway.rbac.dto.UserRoleSummaryDto;
import com.bmi.bot.gateway.rbac.service.RbacService;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rbac")
@RequiredArgsConstructor
public class RbacController {

	private final RbacService rbacService;
	private final ResponseService responseService;

	@GetMapping("/roles")
	@PreAuthorize("hasPermission('ROLE', 'VIEW')")
	public ResponseEntity<ApiResponse<Page<RoleDto>>> getRoles(@CriteriaParam Criteria criteria, Pageable pageable) {
		Page<RoleDto> roles = rbacService.getRoles(criteria, pageable);
		return responseService.toResponse(responseService.success(roles));
	}

	@PostMapping("/roles")
	@PreAuthorize("hasPermission('ROLE', 'CREATE')")
	public ResponseEntity<ApiResponse<RoleDto>> createRole(@Valid @RequestBody RoleCreateRequest request) {
		RoleDto dto = rbacService.createRole(request);
		return responseService.toResponse(responseService.success(dto, "Role created"), HttpStatus.CREATED);
	}

	@GetMapping("/roles/{roleId}")
	@PreAuthorize("hasPermission('ROLE', 'VIEW')")
	public ResponseEntity<ApiResponse<RoleDto>> getRoleById(@PathVariable String roleId) {
		RoleDto dto = rbacService.getRoleById(roleId);
		return responseService.toResponse(responseService.success(dto));
	}

	@PutMapping("/roles/{roleId}")
	@PreAuthorize("hasPermission('ROLE', 'UPDATE')")
	public ResponseEntity<ApiResponse<RoleDto>> updateRole(@PathVariable String roleId, @Valid @RequestBody RoleUpdateRequest request) {
		RoleDto dto = rbacService.updateRole(roleId, request);
		return responseService.toResponse(responseService.success(dto, "Role updated"));
	}

	@DeleteMapping("/roles/{roleId}")
	@PreAuthorize("hasPermission('ROLE', 'DELETE')")
	public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable String roleId) {
		rbacService.deleteRole(roleId);
		return responseService.toResponse(responseService.success(null, "Role deleted"), HttpStatus.NO_CONTENT);
	}

	@GetMapping("/permissions")
	@PreAuthorize("hasPermission('PERMISSION', 'VIEW')")
	public ResponseEntity<ApiResponse<Page<PermissionSummaryDto>>> getPermissions(@CriteriaParam Criteria criteria, Pageable pageable) {
		Page<PermissionSummaryDto> data = rbacService.getPermissions(criteria, pageable);
		return responseService.toResponse(responseService.success(data));
	}

	@GetMapping("/role-permissions")
	@PreAuthorize("hasPermission('ROLE', 'VIEW')")
	public ResponseEntity<ApiResponse<Page<RolePermissionSummaryDto>>> getRolePermissions(@CriteriaParam Criteria criteria, Pageable pageable) {
		Page<RolePermissionSummaryDto> data = rbacService.getRolePermissions(criteria, pageable);
		return responseService.toResponse(responseService.success(data));
	}

	@GetMapping("/user-roles")
	@PreAuthorize("hasPermission('ROLE', 'VIEW')")
	public ResponseEntity<ApiResponse<Page<UserRoleSummaryDto>>> getUserRoles(@CriteriaParam Criteria criteria, Pageable pageable) {
		Page<UserRoleSummaryDto> data = rbacService.getUserRoles(criteria, pageable);
		return responseService.toResponse(responseService.success(data));
	}

	@GetMapping("/users/{userId}/roles")
	@PreAuthorize("hasPermission('ROLE', 'VIEW')")
	public ResponseEntity<ApiResponse<List<UserRoleSummaryDto>>> getUserRoles(@PathVariable String userId) {
		List<UserRoleSummaryDto> roles = rbacService.getUserRoles(userId);
		return responseService.toResponse(responseService.success(roles));
	}

	@PostMapping("/users/{userId}/roles")
	@PreAuthorize("hasPermission('ROLE', 'UPDATE')")
	public ResponseEntity<ApiResponse<Void>> assignRole(@PathVariable String userId, @Valid @RequestBody AssignRoleRequest request) {
		rbacService.assignRole(userId, request.getRoleId());
		return responseService.toResponse(responseService.success(null, "Role assigned"));
	}

	@DeleteMapping("/users/{userId}/roles/{roleId}")
	@PreAuthorize("hasPermission('ROLE', 'UPDATE')")
	public ResponseEntity<ApiResponse<Void>> removeRole(@PathVariable String userId, @PathVariable String roleId) {
		rbacService.removeRole(userId, roleId);
		return responseService.toResponse(responseService.success(null, "Role removed"));
	}
} 