package com.biomedilab.gateway.auth.controller;

import com.biomedilab.gateway.auth.dto.RoleRequest;
import com.biomedilab.gateway.auth.dto.RoleResponse;
import com.biomedilab.gateway.auth.entity.Role;
import com.biomedilab.gateway.auth.service.RoleService;
import com.biomedilab.gateway.rbac.dto.AssignRoleRequest;
import com.biomedilab.gateway.rbac.dto.ModuleGroupDto;
import com.biomedilab.gateway.rbac.dto.PermissionSummaryDto;
import com.biomedilab.gateway.rbac.dto.RoleDto;
import com.biomedilab.gateway.rbac.dto.RoleMatrixResponse;
import com.biomedilab.gateway.rbac.dto.RoleMatrixUpdateRequest;
import com.biomedilab.gateway.rbac.dto.RolePermissionSummaryDto;
import com.biomedilab.gateway.rbac.dto.RoleUserSummaryDto;
import com.biomedilab.gateway.rbac.dto.UserRoleSummaryDto;
import com.biomedilab.gateway.rbac.service.RbacService;
import com.biomedilab.common.audit.Audit;
import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * REST controller for role management
 * Provides CRUD operations for roles with RBAC access control
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "Role management endpoints")
public class RoleController {
    
    private final RoleService roleService;
    private final ResponseService responseService;
    private final RbacService rbacService;
    
    @PostMapping
    @PreAuthorize("hasPermission('ROLE', 'CREATE')")
    @Operation(summary = "Create a new role", description = "Creates a new role with the specified settings")
    @Audit(menu = "ROLE", action = "CREATE")
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(
            @Valid @RequestBody RoleRequest request) {
        
        log.info("Creating new role: {}", request.getRoleName());
        
        Role role = roleService.create(request);
        RoleResponse response = roleService.toResponse(role);
        
        return responseService.toResponse(responseService.success(response, "Role created successfully"), HttpStatus.CREATED);
    }
    
    @GetMapping
    @PreAuthorize("hasPermission('ROLE', 'VIEW')")
    @Operation(summary = "Get all roles", description = "Retrieves all roles with pagination and criteria filtering")
    public ResponseEntity<ApiResponse<Page<RoleDto>>> getAllRoles(
            @CriteriaParam Criteria criteria,
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        
        log.debug("Getting all roles with criteria: {} and pageable: {}", criteria, pageable);
        
        Page<RoleDto> page = rbacService.getRoles(criteria, pageable);
        return responseService.toResponse(responseService.success(page, "Roles retrieved successfully"));
    }

    
    @GetMapping("/active")
    @PreAuthorize("hasPermission('ROLE', 'VIEW')")
    @Operation(summary = "Get all active roles", description = "Retrieves all active roles")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getActiveRoles() {
        
        log.debug("Getting all active roles");
        
        List<Role> roles = roleService.findAllActive();
        List<RoleResponse> responses = roleService.toResponseList(roles);
        
        return responseService.toResponse(responseService.success(responses, "Active roles retrieved successfully"));
    }
    
    @GetMapping("/system")
    @PreAuthorize("hasPermission('ROLE', 'VIEW')")
    @Operation(summary = "Get all system roles", description = "Retrieves all system roles")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getSystemRoles() {
        
        log.debug("Getting all system roles");
        
        List<Role> roles = roleService.findAllSystemRoles();
        List<RoleResponse> responses = roleService.toResponseList(roles);
        
        return responseService.toResponse(responseService.success(responses, "System roles retrieved successfully"));
    }
    
    @GetMapping("/non-system")
    @PreAuthorize("hasPermission('ROLE', 'VIEW')")
    @Operation(summary = "Get all non-system roles", description = "Retrieves all non-system roles")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getNonSystemRoles() {
        
        log.debug("Getting all non-system roles");
        
        List<Role> roles = roleService.findAllNonSystemRoles();
        List<RoleResponse> responses = roleService.toResponseList(roles);
        
        return responseService.toResponse(responseService.success(responses, "Non-system roles retrieved successfully"));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('ROLE', 'VIEW')")
    @Operation(summary = "Get role by ID", description = "Retrieves a specific role by its ID")
    public ResponseEntity<ApiResponse<RoleResponse>> getRoleById(
            @Parameter(description = "Role ID") @PathVariable("id") Role role) {
        
        log.debug("Getting role by ID: {}", role.getId());
        
        RoleResponse response = roleService.toResponse(role);
        
        return responseService.toResponse(responseService.success(response, "Role retrieved successfully"));
    }

    
    @GetMapping("/name/{roleName}")
    @PreAuthorize("hasPermission('ROLE', 'VIEW')")
    @Operation(summary = "Get role by name", description = "Retrieves a specific role by its name")
    public ResponseEntity<ApiResponse<RoleResponse>> getRoleByName(
            @Parameter(description = "Role name") @PathVariable String roleName) {
        
        log.debug("Getting role by name: {}", roleName);
        
        Role role = roleService.findByRoleName(roleName)
            .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));
        
        RoleResponse response = roleService.toResponse(role);
        
        return responseService.toResponse(responseService.success(response, "Role retrieved successfully"));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('ROLE', 'UPDATE')")
    @Operation(summary = "Update role", description = "Updates an existing role")
    @Audit(menu = "ROLE", action = "UPDATE")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRole(
            @Parameter(description = "Role ID") @PathVariable("id") Role role,
            @Valid @RequestBody RoleRequest request) {
        
        log.info("Updating role with ID: {}", role.getId());
        
        Role updatedRole = roleService.update(role, request);
        RoleResponse response = roleService.toResponse(updatedRole);
        
        return responseService.toResponse(responseService.success(response, "Role updated successfully"));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('ROLE', 'DELETE')")
    @Operation(summary = "Delete role", description = "Deletes a role (cannot delete system roles)")
    @Audit(menu = "ROLE", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> deleteRole(
            @Parameter(description = "Role ID") @PathVariable("id") Role role) {
        
        log.info("Deleting role with ID: {}", role.getId());
        
        roleService.delete(role);
        
        return responseService.toResponse(responseService.success(null, "Role deleted successfully"));
    }
    
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasPermission('ROLE', 'UPDATE')")
    @Operation(summary = "Activate role", description = "Activates a role")
    @Audit(menu = "ROLE", action = "ACTIVATE")
    public ResponseEntity<ApiResponse<Void>> activateRole(
            @Parameter(description = "Role ID") @PathVariable("id") Role role) {
        
        log.info("Activating role with ID: {}", role.getId());
        
        roleService.activate(role);
        
        return responseService.toResponse(responseService.success(null, "Role activated successfully"));
    }
    
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasPermission('ROLE', 'UPDATE')")
    @Operation(summary = "Deactivate role", description = "Deactivates a role (cannot deactivate system roles)")
    @Audit(menu = "ROLE", action = "DEACTIVATE")
    public ResponseEntity<ApiResponse<Void>> deactivateRole(
            @Parameter(description = "Role ID") @PathVariable("id") Role role) {
        
        log.info("Deactivating role with ID: {}", role.getId());
        
        roleService.deactivate(role);
        
        return responseService.toResponse(responseService.success(null, "Role deactivated successfully"));
    }
    
    @GetMapping("/check-name/{roleName}")
    @PreAuthorize("hasPermission('ROLE', 'VIEW')")
    @Operation(summary = "Check if role name exists", description = "Checks if a role name already exists")
    public ResponseEntity<ApiResponse<Boolean>> checkRoleNameExists(
            @Parameter(description = "Role name to check") @PathVariable String roleName) {
        
        log.debug("Checking if role name exists: {}", roleName);
        
        boolean exists = roleService.existsByRoleName(roleName);
        
        return responseService.toResponse(responseService.success(exists, "Role name existence checked successfully"));
    }
    
    @PostMapping("/{id}/permissions")
    @PreAuthorize("hasPermission('PERMISSION', 'ASSIGN')")
    @Operation(summary = "Assign permissions to role", description = "Assigns permissions to a specific role")
    @Audit(menu = "ROLE", action = "ASSIGN_PERMISSIONS")
    public ResponseEntity<ApiResponse<Void>> assignPermissions(
            @Parameter(description = "Role ID") @PathVariable("id") Role role,
            @RequestParam Set<String> permissionIds) {
        
        log.info("Assigning {} permissions to role: {}", permissionIds.size(), role.getRoleName());
        
        roleService.assignPermissions(role, permissionIds);
        
        return responseService.toResponse(responseService.success(null, "Permissions assigned successfully"));
    }
    
    @DeleteMapping("/{id}/permissions")
    @PreAuthorize("hasPermission('PERMISSION', 'ASSIGN')")
    @Operation(summary = "Remove permissions from role", description = "Removes permissions from a specific role")
    @Audit(menu = "ROLE", action = "REMOVE_PERMISSIONS")
    public ResponseEntity<ApiResponse<Void>> removePermissions(
            @Parameter(description = "Role ID") @PathVariable("id") Role role,
            @RequestParam Set<String> permissionIds) {
        
        log.info("Removing {} permissions from role: {}", permissionIds.size(), role.getRoleName());
        
        roleService.removePermissions(role, permissionIds);
        
        return responseService.toResponse(responseService.success(null, "Permissions removed successfully"));
    }
    
    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasPermission('ROLE', 'VIEW')")
    @Operation(summary = "Get role permissions", description = "Retrieves all permissions assigned to a role")
    public ResponseEntity<ApiResponse<Set<String>>> getRolePermissions(
            @Parameter(description = "Role ID") @PathVariable("id") Role role) {
        
        log.debug("Getting permissions for role: {}", role.getRoleName());
        
        Set<String> permissions = roleService.getRolePermissions(role);
        
        return responseService.toResponse(responseService.success(permissions, "Role permissions retrieved successfully"));
    }

    @GetMapping("/permissions/summary")
    @PreAuthorize("hasPermission('PERMISSION','VIEW')")
    @Operation(summary = "List permissions (summary)")
    public ResponseEntity<ApiResponse<Page<PermissionSummaryDto>>> listPermissionSummaries(
            @Parameter(description = "Pagination") Pageable pageable) {
        Page<PermissionSummaryDto> data = rbacService.getPermissions(null, pageable);
        return responseService.toResponse(responseService.success(data));
    }

    @GetMapping("/role-permissions/summary")
    @PreAuthorize("hasPermission('ROLE','VIEW')")
    @Operation(summary = "List role-permissions (summary)")
    public ResponseEntity<ApiResponse<Page<RolePermissionSummaryDto>>> listRolePermissionSummaries(
            @Parameter(description = "Pagination") Pageable pageable) {
        Page<RolePermissionSummaryDto> data = rbacService.getRolePermissions(null, pageable);
        return responseService.toResponse(responseService.success(data));
    }

    @GetMapping("/user-roles")
    @PreAuthorize("hasPermission('ROLE','VIEW')")
    @Operation(summary = "List user-role assignments (page)")
    public ResponseEntity<ApiResponse<Page<UserRoleSummaryDto>>> listUserRoles(
            @Parameter(description = "Pagination") Pageable pageable) {
        Page<UserRoleSummaryDto> data = rbacService.getUserRoles(null, pageable);
        return responseService.toResponse(responseService.success(data));
    }

    @GetMapping("/users/{userId}/roles")
    @PreAuthorize("hasPermission('ROLE','VIEW')")
    @Operation(summary = "List roles for a user (summary)")
    public ResponseEntity<ApiResponse<List<UserRoleSummaryDto>>> getRolesForUser(@PathVariable String userId) {
        List<UserRoleSummaryDto> roles = rbacService.getUserRoles(userId);
        return responseService.toResponse(responseService.success(roles));
    }

    @PostMapping("/users/{userId}/roles")
    @PreAuthorize("hasPermission('ROLE','UPDATE')")
    @Operation(summary = "Assign role to user")
    @Audit(menu = "ROLE", action = "USER_ROLE_ASSIGN")
    public ResponseEntity<ApiResponse<Void>> assignRoleToUser(@PathVariable String userId, @Valid @RequestBody AssignRoleRequest request) {
        rbacService.assignRole(userId, request.getRoleId());
        return responseService.toResponse(responseService.success(null, "Role assigned"));
    }

    @DeleteMapping("/users/{userId}/roles/{roleId}")
    @PreAuthorize("hasPermission('ROLE','UPDATE')")
    @Operation(summary = "Remove role from user")
    @Audit(menu = "ROLE", action = "USER_ROLE_REMOVE")
    public ResponseEntity<ApiResponse<Void>> removeRoleFromUser(@PathVariable String userId, @PathVariable String roleId) {
        rbacService.removeRole(userId, roleId);
        return responseService.toResponse(responseService.success(null, "Role removed"));
    }

    // ===== Role matrix endpoints =====

    @GetMapping("/{id}/matrix")
    @PreAuthorize("hasPermission('ROLE','VIEW')")
    @Operation(summary = "Get role matrix")
    public ResponseEntity<ApiResponse<RoleMatrixResponse>> getRoleMatrix(@PathVariable("id") String roleId) {
        RoleMatrixResponse data = rbacService.getRoleMatrix(roleId);
        return responseService.toResponse(responseService.success(data, "Role matrix retrieved"));
    }

    @GetMapping("/matrix/master")
    @PreAuthorize("hasPermission('ROLE','VIEW')")
    @Operation(summary = "Get matrix master (no role)")
    public ResponseEntity<ApiResponse<Map<String, List<ModuleGroupDto>>>> getMatrixMaster() {
        List<ModuleGroupDto> groups = rbacService.getMatrixMaster();
        return responseService.toResponse(responseService.success(Map.of("groups", groups), "Matrix master retrieved"));
    }

    @PutMapping("/{id}/matrix")
    @PreAuthorize("hasPermission('ROLE','UPDATE')")
    @Operation(summary = "Update role matrix (replace)")
    @Audit(menu = "ROLE", action = "UPDATE_MATRIX")
    public ResponseEntity<ApiResponse<Object>> updateRoleMatrix(
        @PathVariable("id") String roleId,
        @Valid @RequestBody RoleMatrixUpdateRequest request
    ) {
        int updated = rbacService.updateRoleMatrix(roleId, request);
        return responseService.toResponse(responseService.success(java.util.Map.of("updatedCount", updated, "roleId", roleId), "Role matrix updated successfully"));
    }

    @GetMapping("/{id}/users")
    @PreAuthorize("hasPermission('ROLE','VIEW')")
    @Operation(summary = "List users in a role (page)")
    public ResponseEntity<ApiResponse<org.springframework.data.domain.Page<RoleUserSummaryDto>>> getUsersInRole(
            @PathVariable("id") String roleId,
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        org.springframework.data.domain.Page<RoleUserSummaryDto> users = rbacService.getUsersInRole(roleId, pageable);
        return responseService.toResponse(responseService.success(users, "Role users retrieved"));
    }
} 