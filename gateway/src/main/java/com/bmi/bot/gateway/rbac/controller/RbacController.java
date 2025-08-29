package com.bmi.bot.gateway.rbac.controller;

import com.bmi.bot.gateway.auth.entity.Role;
import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.entity.UserRole;
import com.bmi.bot.gateway.auth.repository.PermissionRepository;
import com.bmi.bot.gateway.auth.repository.RoleRepository;
import com.bmi.bot.gateway.auth.repository.UserRepository;
import com.bmi.bot.gateway.auth.repository.UserRoleRepository;
import com.bmi.bot.gateway.rbac.dto.RoleDto;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/rbac")
@RequiredArgsConstructor
public class RbacController {

	private final RoleRepository roleRepository;
	private final PermissionRepository permissionRepository;
	private final UserRepository userRepository;
	private final UserRoleRepository userRoleRepository;
	private final ResponseService responseService;

	@GetMapping("/roles")
	@PreAuthorize("hasPermission('ROLE', 'VIEW')")
	public ResponseEntity<ApiResponse<List<RoleDto>>> getRoles() {
		List<Object[]> rows = roleRepository.findRolesWithPermissionCount();
		List<RoleDto> roles = rows.stream().map(row -> {
			Role role = (Role) row[0];
			Long permCount = (Long) row[1];
			RoleDto dto = new RoleDto();
			BeanUtils.copyProperties(role, dto);
			dto.setPermissionCount(permCount != null ? permCount : 0L);
			return dto;
		}).collect(Collectors.toList());
		return ResponseEntity.ok(responseService.success(roles));
	}

	@PostMapping("/roles")
	@PreAuthorize("hasPermission('ROLE', 'CREATE')")
	@Transactional
	public ResponseEntity<ApiResponse<RoleDto>> createRole(@RequestBody RoleDto request) {
		Role role = new Role();
		role.setRoleName(request.getRoleName());
		role.setRoleDescription(request.getRoleDescription());
		role.setActive(request.getActive() != null ? request.getActive() : true);
		role.setSystemRole(Boolean.FALSE);
		Role saved = roleRepository.save(role);
		RoleDto dto = new RoleDto();
		BeanUtils.copyProperties(saved, dto);
		dto.setPermissionCount(0L);
		return ResponseEntity.ok(responseService.success(dto, "Role created"));
	}

	@GetMapping("/roles/{roleId}")
	@PreAuthorize("hasPermission('ROLE', 'VIEW')")
	@Transactional(readOnly = true)
	public ResponseEntity<ApiResponse<RoleDto>> getRoleById(@PathVariable String roleId) {
		Optional<Role> maybe = roleRepository.findById(roleId);
		if (maybe.isEmpty()) return ResponseEntity.notFound().build();
		RoleDto dto = new RoleDto();
		BeanUtils.copyProperties(maybe.get(), dto);
		long cnt = permissionRepository.findPermissionsByRole_Id(roleId).size();
		dto.setPermissionCount(cnt);
		return ResponseEntity.ok(responseService.success(dto));
	}

	@PutMapping("/roles/{roleId}")
	@PreAuthorize("hasPermission('ROLE', 'UPDATE')")
	@Transactional
	public ResponseEntity<ApiResponse<RoleDto>> updateRole(@PathVariable String roleId, @RequestBody RoleDto request) {
		Optional<Role> maybe = roleRepository.findById(roleId);
		if (maybe.isEmpty()) return ResponseEntity.notFound().build();
		Role role = maybe.get();
		if (request.getRoleDescription() != null) role.setRoleDescription(request.getRoleDescription());
		if (request.getActive() != null && role.canBeDeactivated()) role.setActive(request.getActive());
		Role saved = roleRepository.save(role);
		RoleDto dto = new RoleDto();
		BeanUtils.copyProperties(saved, dto);
		long cnt = permissionRepository.findPermissionsByRole_Id(roleId).size();
		dto.setPermissionCount(cnt);
		return ResponseEntity.ok(responseService.success(dto, "Role updated"));
	}

	@DeleteMapping("/roles/{roleId}")
	@PreAuthorize("hasPermission('ROLE', 'DELETE')")
	@Transactional
	public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable String roleId) {
		Optional<Role> maybe = roleRepository.findById(roleId);
		if (maybe.isEmpty()) return ResponseEntity.notFound().build();
		Role role = maybe.get();
		if (!role.canBeDeleted()) {
			return ResponseEntity.badRequest().body(responseService.error("System role cannot be deleted"));
		}
		roleRepository.delete(role);
		return ResponseEntity.ok(responseService.success(null, "Role deleted"));
	}

	@GetMapping("/permissions")
	@PreAuthorize("hasPermission('PERMISSION', 'VIEW')")
	public ResponseEntity<ApiResponse<List<Object>>> getPermissions() {
		List<Object[]> rows = permissionRepository.findPermissionsWithRoleCount();
		List<Object> data = rows.stream().map(row -> {
			com.bmi.bot.gateway.auth.entity.Permission p = (com.bmi.bot.gateway.auth.entity.Permission) row[0];
			Long roleCount = (Long) row[1];
			java.util.Map<String, Object> m = new java.util.HashMap<>();
			m.put("id", p.getId());
			m.put("permissionName", p.getPermissionName());
			m.put("permissionDescription", p.getPermissionDescription());
			m.put("resourceType", p.getResourceType());
			m.put("httpMethod", p.getHttpMethod());
			m.put("resourcePath", p.getResourcePath());
			m.put("action", p.getAction());
			m.put("active", p.isActive());
			m.put("roleCount", roleCount != null ? roleCount : 0L);
			return m;
		}).collect(Collectors.toList());
		return ResponseEntity.ok(responseService.success(data));
	}

	@GetMapping("/users/{userId}/roles")
	@PreAuthorize("hasPermission('ROLE', 'VIEW')")
	public ResponseEntity<ApiResponse<List<Object>>> getUserRoles(@PathVariable String userId) {
		Optional<User> maybe = userRepository.findById(userId);
		if (maybe.isEmpty()) return ResponseEntity.notFound().build();
		List<UserRole> urs = userRoleRepository.findByUserAndActiveTrue(maybe.get());
		List<Object> roles = urs.stream().map(ur -> java.util.Map.of(
			"id", ur.getRole().getId(),
			"roleName", ur.getRole().getRoleName(),
			"active", ur.isActive()
		)).collect(Collectors.toList());
		return ResponseEntity.ok(responseService.success(roles));
	}

	@PostMapping("/users/{userId}/roles")
	@PreAuthorize("hasPermission('ROLE', 'UPDATE')")
	@Transactional
	public ResponseEntity<ApiResponse<Void>> assignRole(@PathVariable String userId, @RequestBody java.util.Map<String, String> body) {
		String roleId = body != null ? body.get("roleId") : null;
		if (roleId == null || roleId.isBlank()) return ResponseEntity.badRequest().body(responseService.error("roleId is required"));
		Optional<User> mu = userRepository.findById(userId);
		Optional<Role> mr = roleRepository.findById(roleId);
		if (mu.isEmpty() || mr.isEmpty()) return ResponseEntity.notFound().build();
		User user = mu.get();
		Role role = mr.get();
		UserRole ur = new UserRole();
		ur.setUser(user);
		ur.setRole(role);
		ur.setActive(true);
		userRoleRepository.save(ur);
		return ResponseEntity.ok(responseService.success(null, "Role assigned"));
	}

	@DeleteMapping("/users/{userId}/roles/{roleId}")
	@PreAuthorize("hasPermission('ROLE', 'UPDATE')")
	@Transactional
	public ResponseEntity<ApiResponse<Void>> removeRole(@PathVariable String userId, @PathVariable String roleId) {
		Optional<User> mu = userRepository.findById(userId);
		Optional<Role> mr = roleRepository.findById(roleId);
		if (mu.isEmpty() || mr.isEmpty()) return ResponseEntity.notFound().build();
		Optional<UserRole> urOpt = userRoleRepository.findByUserAndRoleAndActiveTrue(mu.get(), mr.get());
		if (urOpt.isEmpty()) return ResponseEntity.notFound().build();
		UserRole ur = urOpt.get();
		ur.setActive(false);
		userRoleRepository.save(ur);
		return ResponseEntity.ok(responseService.success(null, "Role removed"));
	}
} 